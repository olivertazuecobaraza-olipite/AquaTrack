package com.olipite.aquatrack.feature.profile.domain.usecase

import com.olipite.aquatrack.feature.auth.domain.model.Session
import com.olipite.aquatrack.feature.profile.FakeProfileRepository
import com.olipite.aquatrack.feature.times.FakeSessionRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class UpdateProfileTest {

    private fun useCase(profileRepository: FakeProfileRepository = FakeProfileRepository()) = UpdateProfile(
        sessionRepository = FakeSessionRepository(Session(userId = "u1")),
        profileRepository = profileRepository,
    )

    @Test
    fun nombre_valido_y_username_valido_persiste() = runTest {
        val result = useCase()("Alejandro Vega", "alexv")

        val success = assertIs<UpdateProfileResult.Success>(result)
        assertEquals("Alejandro Vega", success.profile.fullName)
        assertEquals("alexv", success.profile.username)
    }

    @Test
    fun nombre_demasiado_corto_es_invalido() = runTest {
        assertIs<UpdateProfileResult.InvalidFullName>(useCase()("A", "alexv"))
    }

    @Test
    fun nombre_vacio_es_invalido() = runTest {
        assertIs<UpdateProfileResult.InvalidFullName>(useCase()("   ", "alexv"))
    }

    @Test
    fun nombre_demasiado_largo_es_invalido() = runTest {
        val nombreLargo = "A".repeat(61)
        assertIs<UpdateProfileResult.InvalidFullName>(useCase()(nombreLargo, "alexv"))
    }

    @Test
    fun username_demasiado_corto_es_invalido() = runTest {
        assertIs<UpdateProfileResult.InvalidUsername>(useCase()("Alejandro Vega", "ab"))
    }

    @Test
    fun username_demasiado_largo_es_invalido() = runTest {
        val usernameLargo = "a".repeat(21)
        assertIs<UpdateProfileResult.InvalidUsername>(useCase()("Alejandro Vega", usernameLargo))
    }

    @Test
    fun recorta_espacios_antes_de_validar_y_persistir() = runTest {
        val result = useCase()("  Alejandro Vega  ", "  alexv  ")

        val success = assertIs<UpdateProfileResult.Success>(result)
        assertEquals("Alejandro Vega", success.profile.fullName)
        assertEquals("alexv", success.profile.username)
    }
}
