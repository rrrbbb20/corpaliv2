package cl.corpaliv.albalab.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.corpaliv.albalab.data.model.Feriado
import cl.corpaliv.albalab.data.model.Indicador
import cl.corpaliv.albalab.ui.components.CuerpoPantalla
import cl.corpaliv.albalab.ui.components.Tarjeta
import cl.corpaliv.albalab.ui.components.Titulo
import cl.corpaliv.albalab.viewmodel.ContenidosViewModel
import java.util.Locale

@Composable
fun InicioScreen(
    nombre: String?,
    viewModel: ContenidosViewModel,
    onExplorar: () -> Unit,
    onColaborar: () -> Unit,
    onRegistro: () -> Unit
) {
    val indicadores by viewModel.indicadorList.collectAsState()
    val historias by viewModel.historiaList.collectAsState()
    val feriado by viewModel.feriado.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val errorFeriado by viewModel.errorFeriado.collectAsState()
    val mensajeError = error

    CuerpoPantalla {
        Titulo("Inclusión que conecta", if (nombre == null)
            "Conoce cómo colaborar con CORPALIV y la red Alba Lab."
        else "Hola, $nombre. Gracias por interesarte en la inclusión.")

        if (cargando && indicadores.isEmpty()) {
            Tarjeta("Cargando contenido", "Consultando el catálogo del backend…")
        }
        if (mensajeError != null) {
            Tarjeta("Sin conexión", mensajeError)
            TextButton(onClick = viewModel::fetchTodo) { Text("Reintentar") }
        }

        feriado?.let { TarjetaFeriado(it) }
        if (feriado == null && errorFeriado) {
            Tarjeta("Feriados en Chile",
                "No se pudo consultar la API externa. El resto de la app sigue funcionando.")
        }

        if (indicadores.isNotEmpty()) {
            TarjetaIndicadores(indicadores)
        }

        historias.firstOrNull()?.let { historia ->
            Tarjeta("Historia de impacto",
                "${historia.titulo}. ${historia.resumen.orEmpty()}".trim())
        }

        Tarjeta("¿Quiénes somos?",
            "CORPALIV trabaja por la autonomía, la participación y la inclusión de personas con discapacidad múltiple.")
        Tarjeta("Alba Lab",
            "Red sociolaboral que impulsa la formación y las oportunidades de inclusión laboral.")
        Button(onClick = onExplorar, modifier = Modifier.fillMaxWidth()) {
            Text("Conocer programas y servicios")
        }
        Button(onClick = onColaborar, modifier = Modifier.fillMaxWidth()) { Text("Quiero colaborar") }
        if (nombre == null) {
            OutlinedButton(onClick = onRegistro, modifier = Modifier.fillMaxWidth()) {
                Text("Crear cuenta de colaborador")
            }
        }
    }
}

@Composable
private fun TarjetaFeriado(feriado: Feriado) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Próximo feriado en Chile", fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium)
            Text(feriado.localName.ifBlank { feriado.name },
                fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary)
            Text(fechaCorta(feriado.date), style = MaterialTheme.typography.bodySmall)
            Text("Dato de date.nager.at", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TarjetaIndicadores(indicadores: List<Indicador>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Impacto en números", fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium)

            indicadores.take(3).forEach { indicador ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(indicador.nombre, style = MaterialTheme.typography.bodyMedium)
                        Text("Periodo ${indicador.periodo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "${formatearNumero(indicador.valor)} ${indicador.unidad}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/** "2027-01-01" → "01-01-2027" */
private fun fechaCorta(fecha: String): String {
    val partes = fecha.split("-")
    return if (partes.size == 3) partes.reversed().joinToString("-") else fecha
}

private fun formatearNumero(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toLong().toString()
    else String.format(Locale.forLanguageTag("es-CL"), "%.1f", valor)
