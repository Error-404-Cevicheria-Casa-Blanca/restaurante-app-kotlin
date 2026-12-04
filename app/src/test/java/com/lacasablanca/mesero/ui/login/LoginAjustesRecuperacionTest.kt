package com.lacasablanca.mesero.ui.login

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PRB-99 (H1): el acceso a Ajustes de equipo desde el login solo se ofrece
 * cuando el error es de terminal o de red. El resto de errores no se corrigen
 * cambiando la configuracion del equipo.
 */
class LoginAjustesRecuperacionTest {

    @Test
    fun `un terminal invalido ofrece recuperar ajustes`() {
        assertTrue(ErrorLogin.TERMINAL_INVALIDO.requiereAjustesEquipo)
    }

    @Test
    fun `un error de red ofrece recuperar ajustes`() {
        assertTrue(ErrorLogin.RED.requiereAjustesEquipo)
    }

    @Test
    fun `las credenciales invalidas no ofrecen ajustes`() {
        assertFalse(ErrorLogin.CREDENCIALES.requiereAjustesEquipo)
    }

    @Test
    fun `los campos vacios no ofrecen ajustes`() {
        assertFalse(ErrorLogin.CAMPOS_VACIOS.requiereAjustesEquipo)
    }

    @Test
    fun `sin error no ofrece ajustes`() {
        assertFalse((null as ErrorLogin?).requiereAjustesEquipo)
    }
}
