package cl.corpaliv.albalab.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.corpaliv.albalab.data.model.SolicitudColaboracion
import cl.corpaliv.albalab.ui.components.CuerpoPantalla
import cl.corpaliv.albalab.ui.components.TextoError
import cl.corpaliv.albalab.ui.components.Titulo
import cl.corpaliv.albalab.util.estadoLegible
import cl.corpaliv.albalab.viewmodel.SolicitudViewModel

@Composable
fun SolicitudScreen(viewModel: SolicitudViewModel, emailInicial: String? = null) {
    val context = LocalContext.current
    val tipos by viewModel.tipos.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val creada by viewModel.creada.collectAsState()
    val seguimiento by viewModel.seguimiento.collectAsState()
    val mensajeError = error

    var nombre by rememberSaveable { mutableStateOf("") }
    var organizacion by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf(emailInicial.orEmpty()) }
    var telefono by rememberSaveable { mutableStateOf("") }
    var tipoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var mensaje by rememberSaveable { mutableStateOf("") }
    var acepta by rememberSaveable { mutableStateOf(false) }

    var codigoConsulta by rememberSaveable { mutableStateOf("") }

    CuerpoPantalla {
        Titulo(
            "Solicitud de colaboración",
            "Se envía al backend de CORPALIV y recibirás un código para seguir su estado."
        )

        mensajeError?.let { TextoError(it) }

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre de contacto *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = organizacion,
            onValueChange = { organizacion = it },
            label = { Text("Organización (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Email o teléfono: al menos uno es obligatorio.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text("Tipo de colaboración *", fontWeight = FontWeight.SemiBold)
        if (tipos.isEmpty()) {
            if (cargando) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text("Cargando tipos de colaboración…")
                }
            } else {
                TextButton(onClick = viewModel::fetchTipos) {
                    Text("No se pudieron cargar. Reintentar")
                }
            }
        } else {
            tipos.forEach { tipo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = tipoId == tipo.id,
                        onClick = { tipoId = tipo.id }
                    )
                    Column {
                        Text(tipo.nombre)
                        tipo.descripcion?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = mensaje,
            onValueChange = { mensaje = it },
            label = { Text("Mensaje (opcional)") },
            minLines = 2,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = acepta, onCheckedChange = { acepta = it })
            Text("Acepto la política de privacidad *")
        }

        Button(
            onClick = {
                viewModel.crearSolicitud(
                    nombreContacto = nombre,
                    organizacion = organizacion,
                    email = email,
                    telefono = telefono,
                    tipoColaboracionId = tipoId,
                    mensaje = mensaje,
                    aceptaPrivacidad = acepta
                )
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (cargando) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("Enviar solicitud")
            }
        }

        creada?.let { solicitud ->
            TarjetaSolicitud(
                titulo = "Solicitud enviada",
                solicitud = solicitud,
                onCopiar = {
                    val gestor = context.getSystemService(ClipboardManager::class.java)
                    gestor?.setPrimaryClip(
                        ClipData.newPlainText("Código de seguimiento", solicitud.codigoSeguimiento)
                    )
                },
                onVerEstado = {
                    codigoConsulta = solicitud.codigoSeguimiento
                    viewModel.consultarSeguimiento(solicitud.codigoSeguimiento)
                },
                onNueva = {
                    nombre = ""
                    organizacion = ""
                    email = emailInicial.orEmpty()
                    telefono = ""
                    tipoId = null
                    mensaje = ""
                    acepta = false
                    codigoConsulta = ""
                    viewModel.limpiarResultados()
                }
            )
        }

        HorizontalDivider()

        Text("Seguimiento por código", fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = codigoConsulta,
            onValueChange = { codigoConsulta = it },
            label = { Text("Código de seguimiento") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = { viewModel.consultarSeguimiento(codigoConsulta) },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Consultar estado")
        }

        seguimiento?.let { solicitud ->
            TarjetaSolicitud(
                titulo = "Estado de la solicitud",
                solicitud = solicitud
            )
        }
    }
}

@Composable
private fun TarjetaSolicitud(
    titulo: String,
    solicitud: SolicitudColaboracion,
    onCopiar: (() -> Unit)? = null,
    onVerEstado: (() -> Unit)? = null,
    onNueva: (() -> Unit)? = null
) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(titulo, fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium)
            Text("Código: ${solicitud.codigoSeguimiento}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary)
            Text("Estado: ${estadoLegible(solicitud.estado)}")
            solicitud.tipoColaboracion?.let { Text("Tipo: ${it.nombre}") }
            Text("Contacto: ${solicitud.nombreContacto}")
            solicitud.fechaCreacion?.let { Text("Enviada: ${it.take(10)}") }
            solicitud.mensaje?.takeIf { it.isNotBlank() }?.let { Text(it) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onCopiar != null) {
                    TextButton(onClick = onCopiar) { Text("Copiar código") }
                }
                if (onVerEstado != null) {
                    TextButton(onClick = onVerEstado) { Text("Ver estado") }
                }
                if (onNueva != null) {
                    TextButton(onClick = onNueva) { Text("Enviar otra") }
                }
            }
        }
    }
}
