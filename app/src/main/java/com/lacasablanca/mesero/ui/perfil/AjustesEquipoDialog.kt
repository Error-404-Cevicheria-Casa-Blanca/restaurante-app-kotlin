package com.lacasablanca.mesero.ui.perfil

import android.content.Context
import android.view.LayoutInflater
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.lacasablanca.mesero.R
import com.lacasablanca.mesero.databinding.DialogAjustesEquipoBinding
import com.lacasablanca.mesero.domain.equipo.ErrorTerminal
import com.lacasablanca.mesero.domain.equipo.ErrorUrl
import com.lacasablanca.mesero.ui.common.aplicarMarcoMarea
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Dialogo de Ajustes de equipo (PRB-99) reutilizable por el Perfil y por el
 * Login. Construye el `MaterialAlertDialog`, observa el estado del
 * [AjustesEquipoViewModel] y lo dibuja. El flag [actualizandoCampos] evita que
 * el `setText` programatico dispare `doAfterTextChanged` y borre el aviso de
 * "Configuracion guardada" (H2).
 */
class AjustesEquipoDialog(
    private val contexto: Context,
    private val inflater: LayoutInflater,
    private val viewModel: AjustesEquipoViewModel,
    private val lifecycleOwner: LifecycleOwner
) {

    private var dialogo: AlertDialog? = null
    private var contenido: DialogAjustesEquipoBinding? = null
    private var observacion: Job? = null
    private var actualizandoCampos = false

    fun mostrar() {
        if (dialogo != null) return
        viewModel.abrir()

        val vistas = DialogAjustesEquipoBinding.inflate(inflater)
        val nuevoDialogo = MaterialAlertDialogBuilder(contexto)
            .setView(vistas.root)
            .setCancelable(true)
            .create()

        vistas.entradaAjustesUrl.doAfterTextChanged {
            if (!actualizandoCampos) {
                viewModel.onUrlCambiada(it?.toString().orEmpty())
            }
        }
        vistas.entradaAjustesTerminal.doAfterTextChanged {
            if (!actualizandoCampos) {
                viewModel.onTerminalCambiada(it?.toString().orEmpty())
            }
        }
        vistas.btnGuardarAjustes.setOnClickListener { viewModel.guardar() }
        vistas.btnCancelarAjustes.setOnClickListener { viewModel.cerrar() }
        nuevoDialogo.setOnDismissListener {
            if (dialogo === nuevoDialogo) {
                dialogo = null
                contenido = null
                observacion?.cancel()
                observacion = null
                viewModel.cerrar()
            }
        }
        nuevoDialogo.setCanceledOnTouchOutside(true)
        nuevoDialogo.show()
        nuevoDialogo.aplicarMarcoMarea(contexto)

        dialogo = nuevoDialogo
        contenido = vistas
        render(viewModel.estado.value)
        observacion = lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect(::render)
            }
        }
    }

    fun render(estado: AjustesEquipoUiState) {
        val vistas = contenido ?: return
        if (!estado.abierto) {
            dialogo?.dismiss()
            return
        }

        actualizandoCampos = true
        try {
            if (vistas.entradaAjustesUrl.text?.toString() != estado.url) {
                vistas.entradaAjustesUrl.setText(estado.url)
            }
            if (vistas.entradaAjustesTerminal.text?.toString() != estado.terminal) {
                vistas.entradaAjustesTerminal.setText(estado.terminal)
            }
        } finally {
            actualizandoCampos = false
        }

        vistas.inputAjustesUrl.error = estado.errorUrl?.let { contexto.getString(it.mensajeRes()) }
        vistas.inputAjustesTerminal.error =
            estado.errorTerminal?.let { contexto.getString(it.mensajeRes()) }
        vistas.textoAjustesAyuda.isVisible = estado.errorUrl == null
        vistas.textoAjustesTerminalAyuda.isVisible = estado.avisoTerminalAlIniciar
        vistas.filaGuardandoAjustes.isVisible = estado.guardando
        vistas.textoAjustesExito.isVisible = estado.guardado
        vistas.textoAjustesErrorGeneral.isVisible = estado.errorGeneral
        vistas.btnGuardarAjustes.isEnabled = !estado.guardando
        vistas.btnCancelarAjustes.isEnabled = !estado.guardando
    }

    fun dismiss() {
        observacion?.cancel()
        observacion = null
        dialogo?.dismiss()
        dialogo = null
        contenido = null
    }

    @StringRes
    private fun ErrorUrl.mensajeRes(): Int = when (this) {
        ErrorUrl.VACIA -> R.string.ajustes_equipo_error_url_vacia
        ErrorUrl.SIN_ESQUEMA -> R.string.ajustes_equipo_error_url_sin_esquema
        ErrorUrl.ESQUEMA_NO_PERMITIDO -> R.string.ajustes_equipo_error_url_esquema
        ErrorUrl.SIN_HOST -> R.string.ajustes_equipo_error_url_host
        ErrorUrl.CREDENCIALES -> R.string.ajustes_equipo_error_url_credenciales
        ErrorUrl.CONSULTA -> R.string.ajustes_equipo_error_url_consulta
        ErrorUrl.FORMATO -> R.string.ajustes_equipo_error_url_formato
    }

    @StringRes
    private fun ErrorTerminal.mensajeRes(): Int = when (this) {
        ErrorTerminal.VACIO -> R.string.ajustes_equipo_error_terminal_vacio
        ErrorTerminal.FORMATO -> R.string.ajustes_equipo_error_terminal_formato
    }
}
