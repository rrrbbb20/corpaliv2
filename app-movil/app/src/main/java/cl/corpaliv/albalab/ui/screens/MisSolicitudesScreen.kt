package cl.corpaliv.albalab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.ui.components.CuerpoPantalla
import cl.corpaliv.albalab.ui.components.TextoError
import cl.corpaliv.albalab.ui.components.Titulo
import cl.corpaliv.albalab.util.estadoLegible
import cl.corpaliv.albalab.util.fechaLegible
import cl.corpaliv.albalab.viewmodel.SolicitudViewModel

@Composable
fun MisSolicitudesScreen(viewModel: SolicitudViewModel) {
    val solicitudes by viewModel.misSolicitudes.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    var porCancelar by remember { mutableStateOf<SolicitudColaboracion?>(null) }

    LaunchedEffect(Unit) { viewModel.fetchMisSolicitudes() }

    CuerpoPantalla {
        Titulo(
            "Mis solicitudes",
            "Se asocian al email de tu cuenta. Puedes cancelar mientras no te hayamos contactado."
        )

        error?.let { TextoError(it) }
        mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = viewModel::fetchMisSolicitudes, enabled = !cargando) {
                Text("Actualizar")
            }
            if (cargando) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            }
        }

        if (solicitudes.isEmpty() && !cargando) {
            Text("Todavía no tienes solicitudes con el email de tu cuenta.")
        }

        solicitudes.forEach { solicitud ->
            TarjetaMiSolicitud(
                solicitud = solicitud,
                onCancelar = { porCancelar = solicitud }
            )
        }
    }

    porCancelar?.let { solicitud ->
        AlertDialog(
            onDismissRequest = { porCancelar = null },
            title = { Text("¿Cancelar la solicitud #${solicitud.id}?") },
            text = { Text("La solicitud quedará marcada como cancelada y no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cancelarSolicitud(solicitud.id)
                    porCancelar = null
                }) { Text("Sí, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { porCancelar = null }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun TarjetaMiSolicitud(
    solicitud: SolicitudColaboracion,
    onCancelar: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("#${solicitud.id} · ${estadoLegible(solicitud.estado)}",
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("Código: ${solicitud.codigoSeguimiento}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary)
            solicitud.tipoColaboracion?.let { Text("Tipo: ${it.nombre}") }
            solicitud.organizacion?.takeIf { it.isNotBlank() }?.let { Text("Organización: $it") }
            solicitud.mensaje?.takeIf { it.isNotBlank() }?.let { Text(it) }
            Text("Enviada: ${fechaLegible(solicitud.fechaCreacion)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (solicitud.estado == "RECIBIDA" || solicitud.estado == "EN_REVISION") {
                OutlinedButton(onClick = onCancelar) { Text("Cancelar solicitud") }
            }
        }
    }
}
