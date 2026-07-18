package com.olipite.aquatrack.feature.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import aquatrack.shared.generated.resources.Res
import aquatrack.shared.generated.resources.profile_action_activate_account
import aquatrack.shared.generated.resources.profile_action_cancel
import aquatrack.shared.generated.resources.profile_action_coming_soon
import aquatrack.shared.generated.resources.profile_action_edit
import aquatrack.shared.generated.resources.profile_action_edit_emoji
import aquatrack.shared.generated.resources.profile_action_logout
import aquatrack.shared.generated.resources.profile_action_logout_emoji
import aquatrack.shared.generated.resources.profile_action_save
import aquatrack.shared.generated.resources.profile_favorite_filter_none
import aquatrack.shared.generated.resources.profile_license_emoji
import aquatrack.shared.generated.resources.profile_license_empty
import aquatrack.shared.generated.resources.profile_license_label
import aquatrack.shared.generated.resources.profile_pool_size_option
import aquatrack.shared.generated.resources.profile_section_notifications
import aquatrack.shared.generated.resources.profile_section_notifications_emoji
import aquatrack.shared.generated.resources.profile_section_objectives
import aquatrack.shared.generated.resources.profile_section_objectives_emoji
import aquatrack.shared.generated.resources.profile_section_privacy
import aquatrack.shared.generated.resources.profile_section_privacy_emoji
import aquatrack.shared.generated.resources.profile_section_sports
import aquatrack.shared.generated.resources.profile_section_sports_emoji
import aquatrack.shared.generated.resources.profile_setting_appear_in_ranking
import aquatrack.shared.generated.resources.profile_setting_favorite_filter
import aquatrack.shared.generated.resources.profile_setting_keep_logged_in
import aquatrack.shared.generated.resources.profile_setting_notify_coach
import aquatrack.shared.generated.resources.profile_setting_notify_team_record
import aquatrack.shared.generated.resources.profile_setting_notify_training
import aquatrack.shared.generated.resources.profile_setting_pool_size
import aquatrack.shared.generated.resources.profile_setting_show_times_mode
import aquatrack.shared.generated.resources.profile_settings_error
import aquatrack.shared.generated.resources.profile_show_times_private
import aquatrack.shared.generated.resources.profile_show_times_public
import aquatrack.shared.generated.resources.profile_show_times_team_only
import aquatrack.shared.generated.resources.profile_team_emoji
import aquatrack.shared.generated.resources.profile_team_empty
import aquatrack.shared.generated.resources.profile_team_label
import aquatrack.shared.generated.resources.profile_title_emoji
import aquatrack.shared.generated.resources.screen_profile_subtitle
import aquatrack.shared.generated.resources.screen_profile_title
import aquatrack.shared.generated.resources.stats_error_emoji
import aquatrack.shared.generated.resources.stats_error_message
import aquatrack.shared.generated.resources.stats_error_retry
import com.olipite.aquatrack.core.navigation.TAB_RESELECTED_KEY
import com.olipite.aquatrack.core.ui.components.DoodleButtonVariant
import com.olipite.aquatrack.core.ui.components.DropdownOption
import com.olipite.aquatrack.core.ui.components.DropdownSelector
import com.olipite.aquatrack.core.ui.components.EmptyState
import com.olipite.aquatrack.core.ui.components.PageHeader
import com.olipite.aquatrack.core.ui.components.PrimaryButton
import com.olipite.aquatrack.core.ui.components.bottomNavBarContentPadding
import com.olipite.aquatrack.core.ui.components.estiloLabel
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.feature.profile.domain.model.ProfileSection
import com.olipite.aquatrack.feature.profile.domain.model.ShowTimesMode
import com.olipite.aquatrack.feature.profile.domain.model.UserSettings
import com.olipite.aquatrack.feature.profile.presentation.components.AvatarPreviewModal
import com.olipite.aquatrack.feature.profile.presentation.components.CollapsibleSection
import com.olipite.aquatrack.feature.profile.presentation.components.DataCard
import com.olipite.aquatrack.feature.profile.presentation.components.GoalsList
import com.olipite.aquatrack.feature.profile.presentation.components.ProfileCard
import com.olipite.aquatrack.feature.profile.presentation.components.QuickHistoryCard
import com.olipite.aquatrack.feature.profile.presentation.components.SettingsRow
import com.olipite.aquatrack.feature.profile.presentation.components.ToggleSwitch
import com.olipite.aquatrack.feature.times.domain.model.Estilo
import com.olipite.aquatrack.feature.timer.domain.model.distanciasDisponibles
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Composable **stateful** (docs/05_profile_settings): resuelve el
 * [ProfileViewModel] vía Koin y colecta su estado con ciclo de vida.
 */
@Composable
fun ProfileRoute(savedStateHandle: SavedStateHandle, modifier: Modifier = Modifier) {
    val viewModel: ProfileViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Re-tap en la pestaña "Profile" ya activa (AquaTrackScaffold.onSelect): refresca y sube
    // el scroll arriba del todo en vez de navegar/animar una page nueva.
    val reselectCount by savedStateHandle.getStateFlow(TAB_RESELECTED_KEY, 0).collectAsStateWithLifecycle()
    LaunchedEffect(reselectCount) {
        if (reselectCount > 0) {
            viewModel.onRetry()
            listState.animateScrollToItem(0)
        }
    }

    ProfileScreen(
        state = state,
        onEditarPerfil = viewModel::onEditarPerfil,
        onEditNameChange = viewModel::onEditNameChange,
        onEditUsernameChange = viewModel::onEditUsernameChange,
        onGuardarEdicion = viewModel::onGuardarEdicion,
        onCancelarEdicion = viewModel::onCancelarEdicion,
        onToggleSection = viewModel::onToggleSection,
        onAvatarTap = viewModel::onAvatarTap,
        onAvatarLongPress = viewModel::onAvatarLongPress,
        onCerrarAvatarPreview = viewModel::onCerrarAvatarPreview,
        onToggleNotifyTrainingReminder = viewModel::onToggleNotifyTrainingReminder,
        onToggleNotifyTeamRecord = viewModel::onToggleNotifyTeamRecord,
        onToggleNotifyCoachMessages = viewModel::onToggleNotifyCoachMessages,
        onCambiarShowTimesMode = viewModel::onCambiarShowTimesMode,
        onToggleAppearInRanking = viewModel::onToggleAppearInRanking,
        onToggleKeepLoggedIn = viewModel::onToggleKeepLoggedIn,
        onCambiarPoolSize = viewModel::onCambiarPoolSize,
        onCambiarFiltroFavorito = viewModel::onCambiarFiltroFavorito,
        onRetry = viewModel::onRetry,
        listState = listState,
        modifier = modifier,
    )
}

/** Composable **stateless**: `when` exhaustivo sobre [ProfileUiState]. */
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onEditarPerfil: () -> Unit,
    onEditNameChange: (String) -> Unit,
    onEditUsernameChange: (String) -> Unit,
    onGuardarEdicion: () -> Unit,
    onCancelarEdicion: () -> Unit,
    onToggleSection: (ProfileSection) -> Unit,
    onAvatarTap: () -> Unit,
    onAvatarLongPress: () -> Unit,
    onCerrarAvatarPreview: () -> Unit,
    onToggleNotifyTrainingReminder: (Boolean) -> Unit,
    onToggleNotifyTeamRecord: (Boolean) -> Unit,
    onToggleNotifyCoachMessages: (Boolean) -> Unit,
    onCambiarShowTimesMode: (ShowTimesMode) -> Unit,
    onToggleAppearInRanking: (Boolean) -> Unit,
    onToggleKeepLoggedIn: (Boolean) -> Unit,
    onCambiarPoolSize: (Int) -> Unit,
    onCambiarFiltroFavorito: (Estilo?, Int?) -> Unit,
    onRetry: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier,
) {
    when (state) {
        is ProfileUiState.Loading -> LoadingContent(modifier)
        is ProfileUiState.Content -> ContentState(
            state = state,
            listState = listState,
            onEditarPerfil = onEditarPerfil,
            onEditNameChange = onEditNameChange,
            onEditUsernameChange = onEditUsernameChange,
            onGuardarEdicion = onGuardarEdicion,
            onCancelarEdicion = onCancelarEdicion,
            onToggleSection = onToggleSection,
            onAvatarTap = onAvatarTap,
            onAvatarLongPress = onAvatarLongPress,
            onCerrarAvatarPreview = onCerrarAvatarPreview,
            onToggleNotifyTrainingReminder = onToggleNotifyTrainingReminder,
            onToggleNotifyTeamRecord = onToggleNotifyTeamRecord,
            onToggleNotifyCoachMessages = onToggleNotifyCoachMessages,
            onCambiarShowTimesMode = onCambiarShowTimesMode,
            onToggleAppearInRanking = onToggleAppearInRanking,
            onToggleKeepLoggedIn = onToggleKeepLoggedIn,
            onCambiarPoolSize = onCambiarPoolSize,
            onCambiarFiltroFavorito = onCambiarFiltroFavorito,
            modifier = modifier,
        )
        is ProfileUiState.Error -> ErrorContent(onRetry, modifier)
    }
}

@Composable
private fun ContentState(
    state: ProfileUiState.Content,
    onEditarPerfil: () -> Unit,
    onEditNameChange: (String) -> Unit,
    onEditUsernameChange: (String) -> Unit,
    onGuardarEdicion: () -> Unit,
    onCancelarEdicion: () -> Unit,
    onToggleSection: (ProfileSection) -> Unit,
    onAvatarTap: () -> Unit,
    onAvatarLongPress: () -> Unit,
    onCerrarAvatarPreview: () -> Unit,
    onToggleNotifyTrainingReminder: (Boolean) -> Unit,
    onToggleNotifyTeamRecord: (Boolean) -> Unit,
    onToggleNotifyCoachMessages: (Boolean) -> Unit,
    onCambiarShowTimesMode: (ShowTimesMode) -> Unit,
    onToggleAppearInRanking: (Boolean) -> Unit,
    onToggleKeepLoggedIn: (Boolean) -> Unit,
    onCambiarPoolSize: (Int) -> Unit,
    onCambiarFiltroFavorito: (Estilo?, Int?) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val settings = state.settings

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(
            start = spacing.s3,
            end = spacing.s3,
            top = spacing.s3,
            bottom = bottomNavBarContentPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.s3),
    ) {
        item {
            PageHeader(
                title = stringResource(Res.string.screen_profile_title),
                emoji = stringResource(Res.string.profile_title_emoji),
                subtitle = stringResource(Res.string.screen_profile_subtitle),
            )
        }
        item {
            ProfileCard(
                fullName = state.user.fullName,
                role = state.user.role,
                isEditing = state.isEditing,
                editName = state.editName,
                editUsername = state.editUsername,
                editFullNameError = state.editFullNameError,
                editUsernameError = state.editUsernameError,
                isSaving = state.isSaving,
                onAvatarTap = onAvatarTap,
                onAvatarLongPress = onAvatarLongPress,
                onEditNameChange = onEditNameChange,
                onEditUsernameChange = onEditUsernameChange,
            )
        }
        item {
            DataCard(
                emoji = stringResource(Res.string.profile_license_emoji),
                label = stringResource(Res.string.profile_license_label),
                value = state.user.licenseNumber,
                emptyValue = stringResource(Res.string.profile_license_empty),
            )
        }
        item {
            DataCard(
                emoji = stringResource(Res.string.profile_team_emoji),
                label = stringResource(Res.string.profile_team_label),
                value = state.user.teamName,
                emptyValue = stringResource(Res.string.profile_team_empty),
            )
        }
        item {
            CollapsibleSection(
                title = stringResource(Res.string.profile_section_objectives),
                emoji = stringResource(Res.string.profile_section_objectives_emoji),
                expanded = ProfileSection.OBJECTIVES in state.openSections,
                onToggle = { onToggleSection(ProfileSection.OBJECTIVES) },
            ) {
                GoalsList(state.goals)
            }
        }
        item {
            CollapsibleSection(
                title = stringResource(Res.string.profile_section_notifications),
                emoji = stringResource(Res.string.profile_section_notifications_emoji),
                expanded = ProfileSection.NOTIFICATIONS in state.openSections,
                onToggle = { onToggleSection(ProfileSection.NOTIFICATIONS) },
            ) {
                SettingsRow(stringResource(Res.string.profile_setting_notify_training)) {
                    ToggleSwitch(settings.notifyTrainingReminder, onToggleNotifyTrainingReminder, enabled = !state.isSaving)
                }
                SettingsRow(stringResource(Res.string.profile_setting_notify_team_record)) {
                    ToggleSwitch(settings.notifyTeamRecord, onToggleNotifyTeamRecord, enabled = !state.isSaving)
                }
                SettingsRow(stringResource(Res.string.profile_setting_notify_coach)) {
                    ToggleSwitch(settings.notifyCoachMessages, onToggleNotifyCoachMessages, enabled = !state.isSaving)
                }
            }
        }
        item {
            CollapsibleSection(
                title = stringResource(Res.string.profile_section_privacy),
                emoji = stringResource(Res.string.profile_section_privacy_emoji),
                expanded = ProfileSection.PRIVACY in state.openSections,
                onToggle = { onToggleSection(ProfileSection.PRIVACY) },
            ) {
                SettingsRow(stringResource(Res.string.profile_setting_show_times_mode)) {
                    ShowTimesModeSelector(settings.showTimesMode, onCambiarShowTimesMode)
                }
                SettingsRow(stringResource(Res.string.profile_setting_appear_in_ranking)) {
                    ToggleSwitch(settings.appearInRanking, onToggleAppearInRanking, enabled = !state.isSaving)
                }
                SettingsRow(stringResource(Res.string.profile_setting_keep_logged_in)) {
                    ToggleSwitch(settings.keepLoggedIn, onToggleKeepLoggedIn, enabled = !state.isSaving)
                }
            }
        }
        item {
            CollapsibleSection(
                title = stringResource(Res.string.profile_section_sports),
                emoji = stringResource(Res.string.profile_section_sports_emoji),
                expanded = ProfileSection.SPORTS in state.openSections,
                onToggle = { onToggleSection(ProfileSection.SPORTS) },
            ) {
                SettingsRow(stringResource(Res.string.profile_setting_pool_size)) {
                    PoolSizeSelector(settings.poolSize, onCambiarPoolSize)
                }
                SettingsRow(stringResource(Res.string.profile_setting_favorite_filter)) {
                    FavoriteFilterSelector(settings, onCambiarFiltroFavorito)
                }
            }
        }
        item { QuickHistoryCard(state.quickHistory) }

        if (state.settingsErrorVisible) {
            item {
                Text(
                    text = stringResource(Res.string.profile_settings_error),
                    color = AquaTrackTheme.colors.danger,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            if (state.isEditing) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.s2)) {
                    PrimaryButton(
                        text = stringResource(Res.string.profile_action_save),
                        variant = DoodleButtonVariant.SUCCESS,
                        onClick = onGuardarEdicion,
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    PrimaryButton(
                        text = stringResource(Res.string.profile_action_cancel),
                        variant = DoodleButtonVariant.SECONDARY,
                        onClick = onCancelarEdicion,
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                PrimaryButton(
                    text = stringResource(Res.string.profile_action_edit),
                    emoji = stringResource(Res.string.profile_action_edit_emoji),
                    variant = DoodleButtonVariant.PRIMARY,
                    onClick = onEditarPerfil,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s1)) {
                PrimaryButton(
                    text = stringResource(Res.string.profile_action_activate_account),
                    variant = DoodleButtonVariant.SECONDARY,
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                PrimaryButton(
                    text = stringResource(Res.string.profile_action_logout),
                    emoji = stringResource(Res.string.profile_action_logout_emoji),
                    variant = DoodleButtonVariant.DANGER,
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(Res.string.profile_action_coming_soon),
                    color = AquaTrackTheme.colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }

    if (state.showAvatarPreview) {
        AvatarPreviewModal(onDismiss = onCerrarAvatarPreview)
    }
}

@Composable
private fun ShowTimesModeSelector(selected: ShowTimesMode, onSelect: (ShowTimesMode) -> Unit) {
    val labels = mapOf(
        ShowTimesMode.PUBLIC to stringResource(Res.string.profile_show_times_public),
        ShowTimesMode.TEAM_ONLY to stringResource(Res.string.profile_show_times_team_only),
        ShowTimesMode.PRIVATE to stringResource(Res.string.profile_show_times_private),
    )
    DropdownSelector(
        selected = DropdownOption(selected, labels.getValue(selected)),
        options = ShowTimesMode.entries.map { DropdownOption(it, labels.getValue(it)) },
        onSelect = onSelect,
    )
}

@Composable
private fun PoolSizeSelector(selected: Int, onSelect: (Int) -> Unit) {
    val options = listOf(25, 50)
    DropdownSelector(
        selected = DropdownOption(selected, stringResource(Res.string.profile_pool_size_option, selected)),
        options = options.map { DropdownOption(it, stringResource(Res.string.profile_pool_size_option, it)) },
        onSelect = onSelect,
    )
}

@Composable
private fun FavoriteFilterSelector(settings: UserSettings, onChange: (Estilo?, Int?) -> Unit) {
    val sinPreferencia = stringResource(Res.string.profile_favorite_filter_none)
    Row(horizontalArrangement = Arrangement.spacedBy(AquaTrackTheme.spacing.s1)) {
        DropdownSelector(
            selected = DropdownOption(
                settings.defaultStroke,
                settings.defaultStroke?.let { estiloLabel(it) } ?: sinPreferencia,
            ),
            options = listOf(DropdownOption<Estilo?>(null, sinPreferencia)) +
                Estilo.entries.map { DropdownOption(it, estiloLabel(it)) },
            onSelect = { onChange(it, settings.defaultDistance) },
        )
        DropdownSelector(
            selected = DropdownOption(
                settings.defaultDistance,
                settings.defaultDistance?.let { stringResource(Res.string.profile_pool_size_option, it) } ?: sinPreferencia,
            ),
            options = listOf(DropdownOption<Int?>(null, sinPreferencia)) +
                distanciasDisponibles().map { DropdownOption(it, stringResource(Res.string.profile_pool_size_option, it)) },
            onSelect = { onChange(settings.defaultStroke, it) },
        )
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AquaTrackTheme.spacing.s3),
    ) {
        PageHeader(
            title = stringResource(Res.string.screen_profile_title),
            emoji = stringResource(Res.string.profile_title_emoji),
            subtitle = stringResource(Res.string.screen_profile_subtitle),
        )
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AquaTrackTheme.spacing.s4),
    ) {
        EmptyState(
            emoji = stringResource(Res.string.stats_error_emoji),
            message = stringResource(Res.string.stats_error_message),
            action = {
                PrimaryButton(
                    text = stringResource(Res.string.stats_error_retry),
                    variant = DoodleButtonVariant.DANGER,
                    onClick = onRetry,
                )
            },
        )
    }
}
