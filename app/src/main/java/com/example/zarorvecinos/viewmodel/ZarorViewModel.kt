package com.example.zarorvecinos.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.example.zarorvecinos.model.Borrador
import com.example.zarorvecinos.model.ConflictoReserva
import com.example.zarorvecinos.model.Formulario
import com.example.zarorvecinos.model.Movimiento
import com.example.zarorvecinos.model.Reserva
import com.example.zarorvecinos.model.Estados
import com.example.zarorvecinos.network.SesionActual
import com.example.zarorvecinos.repository.ZarorRepository
import com.example.zarorvecinos.repository.FormularioCodec.codificar
import com.example.zarorvecinos.repository.FormularioCodec.decodificar
import com.example.zarorvecinos.validation.Validacion
import com.example.zarorvecinos.native.NotificacionesManager
import java.io.IOException

class ZarorViewModel @JvmOverloads constructor(
    application: Application, private val saved: SavedStateHandle,
    private val repo: ZarorRepository = ZarorRepository(application),
    private val avisos: NotificacionesManager = NotificacionesManager(application)
) : AndroidViewModel(application) {
    private val _pantalla = MutableStateFlow(Pantalla(formulario = saved.get<String>("formulario")?.let { runCatching { decodificar(it) }.getOrNull() }))
    val pantalla = _pantalla.asStateFlow()
    private var autoGuardado: Job? = null
    private var ultimoAviso: String? = null
    private fun registrarError(e: Throwable) {
        Log.e("ZarorMVP", "Operación fallida", e)
        _pantalla.update { it.copy(error = when (e) {
            is ConflictoReserva -> e.message
            is IOException -> "No se pudo conectar con el servidor. Se muestran los últimos datos guardados."
            else -> "No se pudo completar la operación. Revisa los datos o inténtalo nuevamente."
        }) }
    }
    val reservas = repo.reservas.catch { registrarError(it); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val movimientos = repo.movimientos.catch { registrarError(it); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val borradores = repo.borradores.catch { registrarError(it); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun persistirEstado(f: Formulario?) { saved["formulario"] = f?.let(::codificar) }
    fun mensajeConsumido() { _pantalla.update { it.copy(mensaje = null) } }
    fun limpiarError() { _pantalla.update { it.copy(error = null) } }
    private fun trabajo(accion: suspend () -> Unit) {
        if (_pantalla.value.ocupado) return
        _pantalla.update { it.copy(ocupado = true, error = null) }
        viewModelScope.launch {
            try { autoGuardado?.cancelAndJoin(); accion() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { registrarError(e) }
            finally { _pantalla.update { it.copy(ocupado = false) } }
        }
    }
    /** Descarga reservas y movimientos desde el microservicio y actualiza la copia local. */
    fun sincronizar() {
        viewModelScope.launch {
            try { avisarCambios(repo.sincronizar()) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { registrarError(e) }
        }
    }
    fun seccion(valor: String) {
        if (_pantalla.value.formulario != null) { salir(valor); return }
        _pantalla.update { it.copy(seccion = valor, error = null) }
        sincronizar()
    }
    fun abrir(tipo: String) = trabajo {
        val draft = repo.leer(tipo)
        val form = draft?.let { decodificar(it.contenido) } ?: Formulario(tipo = tipo)
        persistirEstado(form)
        _pantalla.update { it.copy(formulario = form, errores = emptyMap(), revisado = false, resumen = false) }
    }
    fun editar(r: Reserva) = abrirEdicion(Formulario(tipo = "RESERVA", id = r.id, nombre = r.nombreSolicitante,
        concepto = r.observaciones, fecha = Validacion.mostrarFecha(r.fecha), inicio = r.horaInicio, fin = r.horaTermino,
        asistentes = r.asistentes.toString(), foto = r.uriFoto))
    fun editar(m: Movimiento) = abrirEdicion(Formulario(tipo = "FINANZAS", id = m.id, concepto = m.concepto,
        fecha = Validacion.mostrarFecha(m.fecha), monto = m.monto.toString(), movimiento = m.tipo, foto = m.uriFoto))
    private fun abrirEdicion(f: Formulario) {
        if (_pantalla.value.ocupado) return
        persistirEstado(f)
        _pantalla.update { it.copy(formulario = f, errores = emptyMap(), revisado = false, resumen = false, error = null) }
    }
    fun cambiar(transformar: (Formulario) -> Formulario) {
        val p = _pantalla.value
        if (p.ocupado) return
        val f = p.formulario?.let(transformar) ?: return
        persistirEstado(f)
        _pantalla.update { it.copy(formulario = f, errores = if (it.revisado) Validacion.errores(f) else emptyMap(), error = null, resumen = false) }
        autoGuardado?.cancel()
        if (f.id != 0) return // las ediciones de registros existentes no se guardan como borrador
        autoGuardado = viewModelScope.launch {
            delay(350)
            try {
                if (f.tieneDatos) repo.guardar(Borrador(f.tipo, codificar(f), System.currentTimeMillis()))
                else repo.descartar(f.tipo)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { registrarError(e) }
        }
    }
    fun revisar() {
        val f = _pantalla.value.formulario ?: return
        val errores = Validacion.errores(f)
        _pantalla.update { it.copy(errores = errores, revisado = true, resumen = errores.isEmpty(), error = null) }
    }
    fun cerrarResumen() { if (!_pantalla.value.ocupado) _pantalla.update { it.copy(resumen = false) } }
    fun guardar() {
        val f = _pantalla.value.formulario ?: return
        if (!_pantalla.value.resumen) return
        val errores = Validacion.errores(f)
        if (errores.isNotEmpty()) { _pantalla.update { it.copy(errores = errores, revisado = true, resumen = false) }; return }
        trabajo {
            val iso = requireNotNull(Validacion.fechaIso(f.fecha))
            if (f.tipo == "RESERVA") {
                repo.guardar(Reserva(id = f.id, nombreSolicitante = f.nombre.trim(), espacio = "Sede vecinal", fecha = iso,
                    horaInicio = f.inicio, horaTermino = f.fin, asistentes = f.asistentes.toInt(),
                    observaciones = f.concepto.trim(), uriFoto = f.foto))
            } else {
                repo.guardar(Movimiento(id = f.id, concepto = f.concepto.trim(), tipo = f.movimiento,
                    monto = f.monto.toLong(), fecha = iso, uriFoto = f.foto))
                if (f.id == 0) avisos.publicar((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), "Nuevo movimiento financiero",
                    "Se registró un ${if (f.movimiento == "INGRESO") "ingreso" else "gasto"}. Abre Finanzas para revisarlo.", "FINANZAS")
            }
            persistirEstado(null)
            _pantalla.update { it.copy(formulario = null, resumen = false, errores = emptyMap(),
                seccion = if (f.tipo == "RESERVA") "RESERVAS" else "FINANZAS", mensaje = "Registro guardado correctamente.") }
            ultimoAviso = null
        }
    }
    private suspend fun almacenarBorrador(f: Formulario) {
        if (f.id != 0) return
        if (!f.tieneDatos) { repo.descartar(f.tipo); return }
        val contenido = codificar(f)
        repo.guardar(Borrador(f.tipo, contenido, System.currentTimeMillis()))
        if (ultimoAviso != contenido) {
            avisos.publicar(if (f.tipo == "RESERVA") 101 else 102, "Tienes un formulario en borradores",
                "Tus datos están guardados en este dispositivo. Toca para continuar.", "BORRADORES")
            ultimoAviso = contenido
        }
    }
    fun salir(destino: String? = null) {
        val f = _pantalla.value.formulario ?: return
        trabajo {
            almacenarBorrador(f)
            persistirEstado(null)
            _pantalla.update { it.copy(formulario = null, resumen = false, errores = emptyMap(),
                seccion = destino ?: if (f.tipo == "RESERVA") "RESERVAS" else "FINANZAS",
                mensaje = if (f.id == 0 && f.tieneDatos) "Borrador guardado." else null) }
        }
    }
    fun segundoPlano() {
        val p = _pantalla.value
        val f = p.formulario ?: return
        if (p.ocupado || p.capturando || !f.tieneDatos || f.id != 0) return
        trabajo { almacenarBorrador(f) }
    }
    fun descartar(tipo: String) = trabajo {
        repo.descartar(tipo)
        if (_pantalla.value.formulario?.tipo == tipo) {
            persistirEstado(null)
            _pantalla.update { it.copy(formulario = null, resumen = false, errores = emptyMap()) }
        }
    }
    fun cancelar(r: Reserva) = cambiarEstado(r, Estados.CANCELADA, "Reserva cancelada. El horario queda disponible.")
    fun aprobar(r: Reserva) = cambiarEstado(r, Estados.APROBADA, "Reserva aprobada.")
    fun rechazar(r: Reserva) = cambiarEstado(r, Estados.RECHAZADA, "Reserva rechazada.")
    private fun cambiarEstado(r: Reserva, estado: String, mensaje: String) = trabajo {
        repo.cambiarEstado(r, estado)
        _pantalla.update { it.copy(mensaje = mensaje) }
    }
    /** Notifica al vecino cuando la directiva aprueba o rechaza una de sus reservas. */
    private fun avisarCambios(cambios: List<Reserva>) {
        cambios.filter { it.usuarioId != null && it.usuarioId == SesionActual.usuarioId }.forEach { r ->
            avisos.publicar(200 + r.id, "Tu reserva fue ${Estados.etiqueta(r.estado).lowercase()}",
                "Sede vecinal, ${Validacion.mostrarFecha(r.fecha)} de ${r.horaInicio} a ${r.horaTermino}.", "RESERVAS")
        }
    }
    fun eliminarReserva(id: Int) = trabajo { repo.eliminarReserva(id); _pantalla.update { it.copy(mensaje = "Reserva eliminada.") } }
    fun eliminarMovimiento(id: Int) = trabajo { repo.eliminarMovimiento(id); _pantalla.update { it.copy(mensaje = "Movimiento eliminado.") } }
    fun captura(valor: Boolean) { _pantalla.update { it.copy(capturando = valor) } }
    fun foto(uri: String?) { captura(false); cambiar { it.copy(foto = uri) } }
}
