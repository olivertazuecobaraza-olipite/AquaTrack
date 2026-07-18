package com.olipite.aquatrack.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.olipite.aquatrack.core.common.AppResult
import com.olipite.aquatrack.core.common.DispatcherProvider
import com.olipite.aquatrack.feature.profile.domain.model.ProfileDashboard
import com.olipite.aquatrack.feature.profile.domain.model.ProfileSection
import com.olipite.aquatrack.feature.profile.domain.model.ShowTimesMode
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings
import com.olipite.aquatrack.feature.profile.domain.usecase.ObserveProfileDashboard
import com.olipite.aquatrack.feature.profile.domain.usecase.UpdateProfile
import com.olipite.aquatrack.feature.profile.domain.usecase.UpdateProfileResult
import com.olipite.aquatrack.feature.profile.domain.usecase.UpdateSettings
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * ViewModel de Perfil (MVVM + UDF, rules.md §3.1). La actualización de
 * ajustes es optimista **sin bookkeeping manual**: como `SettingsRepositoryImpl`
 * solo actualiza su `StateFlow` interno tras persistir con éxito, un fallo deja
 * el valor previo intacto y el siguiente `combine` ya refleja la reversión —
 * el "revertir si falla" del spec §6 sale gratis de la arquitectura reactiva.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    observeProfileDashboard: ObserveProfileDashboard,
    private val updateProfile: UpdateProfile,
    private val updateSettings: UpdateSettings,
    private val dispatchers: DispatcherProvider,
) : ViewModel() {

    private data class LocalUiState(
        val isEditing: Boolean = false,
        val editName: String = "",
        val editUsername: String = "",
        val editFullNameError: Boolean = false,
        val editUsernameError: Boolean = false,
        val isSaving: Boolean = false,
        val showAvatarPreview: Boolean = false,
        val openSections: Set<ProfileSection> = setOf(ProfileSection.OBJECTIVES),
        val settingsErrorVisible: Boolean = false,
    )

    private val retryTrigger = MutableStateFlow(0)
    private val localState = MutableStateFlow(LocalUiState())
    private var settingsErrorHideJob: Job? = null

    val uiState: StateFlow<ProfileUiState> = combine(
        retryTrigger.flatMapLatest { observeProfileDashboard() },
        localState,
        ::toContent,
    )
        .catch { emit(ProfileUiState.Error) }
        .flowOn(dispatchers.default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ProfileUiState.Loading,
        )

    /** Entra en modo edición precargando los valores actuales (spec §4). */
    fun onEditarPerfil() {
        val current = currentContentOrNull() ?: return
        localState.update {
            it.copy(
                isEditing = true,
                editName = current.user.fullName,
                editUsername = current.user.username,
                editFullNameError = false,
                editUsernameError = false,
            )
        }
    }

    fun onEditNameChange(value: String) = localState.update { it.copy(editName = value, editFullNameError = false) }

    fun onEditUsernameChange(value: String) =
        localState.update { it.copy(editUsername = value, editUsernameError = false) }

    /** Descarta los cambios y restaura los valores originales (spec §4). */
    fun onCancelarEdicion() = localState.update {
        it.copy(isEditing = false, editFullNameError = false, editUsernameError = false)
    }

    /** Valida y persiste; si falla la validación, marca el campo y no sale de edición. */
    fun onGuardarEdicion() {
        val local = localState.value
        if (local.isSaving) return
        localState.update { it.copy(isSaving = true) }
        viewModelScope.launch(dispatchers.main) {
            when (updateProfile(local.editName, local.editUsername)) {
                is UpdateProfileResult.Success -> localState.update {
                    it.copy(isEditing = false, isSaving = false, editFullNameError = false, editUsernameError = false)
                }
                is UpdateProfileResult.InvalidFullName -> localState.update {
                    it.copy(isSaving = false, editFullNameError = true)
                }
                is UpdateProfileResult.InvalidUsername -> localState.update {
                    it.copy(isSaving = false, editUsernameError = true)
                }
                is UpdateProfileResult.PersistenceFailed -> localState.update { it.copy(isSaving = false) }
            }
        }
    }

    /** Pliega/despliega una sección de forma independiente (spec §6). */
    fun onToggleSection(section: ProfileSection) = localState.update { state ->
        val openSections = if (section in state.openSections) state.openSections - section else state.openSections + section
        state.copy(openSections = openSections)
    }

    /** Toque corto en el avatar: sin galería real todavía (decisión 2026-07-08, docs §7.6). */
    fun onAvatarTap() = Unit

    fun onAvatarLongPress() = localState.update { it.copy(showAvatarPreview = true) }

    fun onCerrarAvatarPreview() = localState.update { it.copy(showAvatarPreview = false) }

    fun onRetry() {
        retryTrigger.value += 1
    }

    fun onToggleNotifyTrainingReminder(value: Boolean) = updateAndPersist { it.copy(notifyTrainingReminder = value) }
    fun onToggleNotifyTeamRecord(value: Boolean) = updateAndPersist { it.copy(notifyTeamRecord = value) }
    fun onToggleNotifyCoachMessages(value: Boolean) = updateAndPersist { it.copy(notifyCoachMessages = value) }
    fun onCambiarShowTimesMode(mode: ShowTimesMode) = updateAndPersist { it.copy(showTimesMode = mode) }
    fun onToggleAppearInRanking(value: Boolean) = updateAndPersist { it.copy(appearInRanking = value) }
    fun onToggleKeepLoggedIn(value: Boolean) = updateAndPersist { it.copy(keepLoggedIn = value) }
    fun onCambiarPoolSize(poolSize: Int) = updateAndPersist { it.copy(poolSize = poolSize) }
    fun onCambiarFiltroFavorito(estilo: Estilo?, distanciaMetros: Int?) =
        updateAndPersist { it.copy(defaultStroke = estilo, defaultDistance = distanciaMetros) }

    private fun updateAndPersist(transform: (UserSettings) -> UserSettings) {
        val current = currentContentOrNull()?.settings ?: return
        persist(transform(current))
    }

    private fun persist(newSettings: UserSettings) {
        viewModelScope.launch(dispatchers.main) {
            val result = updateSettings(newSettings)
            if (result is AppResult.Failure) {
                localState.update { it.copy(settingsErrorVisible = true) }
                scheduleHideSettingsError()
            }
        }
    }

    private fun scheduleHideSettingsError() {
        settingsErrorHideJob?.cancel()
        settingsErrorHideJob = viewModelScope.launch(dispatchers.main) {
            delay(SETTINGS_ERROR_VISIBLE_DURATION)
            localState.update { it.copy(settingsErrorVisible = false) }
        }
    }

    private fun currentContentOrNull(): ProfileUiState.Content? = uiState.value as? ProfileUiState.Content

    private fun toContent(dashboard: ProfileDashboard, local: LocalUiState): ProfileUiState = ProfileUiState.Content(
        user = dashboard.user,
        quickHistory = dashboard.quickHistory,
        goals = dashboard.goals,
        settings = dashboard.settings,
        isEditing = local.isEditing,
        editName = local.editName,
        editUsername = local.editUsername,
        editFullNameError = local.editFullNameError,
        editUsernameError = local.editUsernameError,
        isSaving = local.isSaving,
        showAvatarPreview = local.showAvatarPreview,
        openSections = local.openSections,
        settingsErrorVisible = local.settingsErrorVisible,
    )

    override fun onCleared() {
        settingsErrorHideJob?.cancel()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        val SETTINGS_ERROR_VISIBLE_DURATION = 3.seconds
    }
}
