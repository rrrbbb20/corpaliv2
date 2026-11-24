package cl.corpaliv.albalab.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.corpaliv.albalab.data.model.HistorialCambio
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.ui.components.CuerpoPantalla
import cl.corpaliv.albalab.ui.components.TextoError
import cl.corpaliv.albalab.ui.components.Titulo
import cl.corpaliv.albalab.util.estadoLegible
import cl.corpaliv.albalab.util.fechaLegible
import cl.corpaliv.albalab.viewmodel.GestionViewModel

private val ESTADOS = listOf(
    "RECIBIDA", "EN_REVISION", "CONTACTADO", "CONCRETADO", "DESCARTADO", "CANCELADA"
)

@Composable
fun GestionScreen(viewModel: GestionViewModel) {
    val solicitudes by viewModel.solicitudes.collectAsState()
    val resumen by viewModel.resumen.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val historial by viewModel.historial.collectAsState()
    val seleccionada by viewModel.seleccionada.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    LaunchedEffect(Unit) { viewModel.fetch() }

    CuerpoPantalla {
        Titulo(
            "Gestión de solicitudes",
            "Lista, filtra y cambia el estado de las solicitudes recibidas."
        )
        error?.let { TextoError(it) }
        mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        if (resumen.isNotEmpty()) TarjetaResumen(resumen)

        Text("Filtrar por estado", fontWeight = FontWeight.SemiBold)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filtro == null,
                onClick = { viewModel.filtrar(null) },
                label = { Text("Todas") }
            )
            ESTADOS.forEach { estado ->
                FilterChip(
                    selected = filtro == estado,
                    onClick = { viewModel.filtrar(estado) },
                    label = { Text(estadoLegible(estado)) }
                )
            }
        }

        if (cargando) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("Consultando el backend…")
            }
        }

        if (solicitudes.isEmpty() && !cargando) {
            Text("No hay solicitudes para este filtro.")
        }

        solicitudes.forEach { solicitud ->
            TarjetaSolicitudGestion(
                solicitud = solicitud,
                onCambiar = { nuevo -> viewModel.cambiarEstado(solicitud.id, nuevo) },
                onHistorial = { viewModel.verHistorial(solicitud) }
            )
        }

        val actual = seleccionada
        if (actual != null) {
            TarjetaHistorial(actual, historial, onCerrar = viewModel::limpiarHistorial)
        }
    }
}

@Composable
private fun TarjetaResumen(resumen: Map<String, Long>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Resumen por estado", fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium)
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                ESTADOS.forEach { estado ->
                    Column {
                        Text(estadoLegible(estado), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${resumen[estado] ?: 0}", fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaSolicitudGestion(
    solicitud: SolicitudColaboracion,
    onCambiar: (String) -> Unit,
    onHistorial: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("#${solicitud.id} · ${solicitud.nombreContacto}",
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("Estado: ${estadoLegible(solicitud.estado)}")
            solicitud.tipoColaboracion?.let { Text("Tipo: ${it.nombre}") }
            val contactos = listOfNotNull(solicitud.email, solicitud.telefono)
                .filter { it.isNotBlank() }
            if (contactos.isNotEmpty()) Text("Contacto: ${contactos.joinToString(" · ")}")
            solicitud.organizacion?.takeIf { it.isNotBlank() }?.let { Text("Organización: $it") }
            solicitud.mensaje?.takeIf { it.isNotBlank() }?.let { Text(it) }
            solicitud.fechaCreacion?.let {
                Text("Enviada: ${it.take(10)}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            val siguientes = siguientesEstados(solicitud.estado)
            if (siguientes.isNotEmpty()) {
                Text("Cambiar estado", style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    siguientes.forEach { estado ->
                        OutlinedButton(onClick = { onCambiar(estado) }) {
                            Text(estadoLegible(estado))
                        }
                    }
                }
            }
            TextButton(onClick = onHistorial) { Text("Ver historial") }
        }
    }
}

@Composable
private fun TarjetaHistorial(
    solicitud: SolicitudColaboracion,
    historial: List<HistorialCambio>,
    onCerrar: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Historial de #${solicitud.id}", fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onCerrar) { Text("Cerrar") }
            }
            if (historial.isEmpty()) {
                Text("Sin cambios registrados.")
            }
            historial.forEach { cambio ->
                Text("${cambio.estadoAnterior ?: "—"} → ${cambio.estadoNuevo}",
                    fontWeight = FontWeight.SemiBold)
                cambio.observacionInterna?.takeIf { it.isNotBlank() }?.let { Text(it) }
                Text("${cambio.usuarioGestor.orEmpty()} · ${fechaLegible(cambio.fechaCambio)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun siguientesEstados(estado: String): List<String> = when (estado) {
    "RECIBIDA" -> listOf("EN_REVISION", "DESCARTADO")
    "EN_REVISION" -> listOf("CONTACTADO", "DESCARTADO")
    "CONTACTADO" -> listOf("CONCRETADO", "DESCARTADO")
    else -> emptyList()
}
