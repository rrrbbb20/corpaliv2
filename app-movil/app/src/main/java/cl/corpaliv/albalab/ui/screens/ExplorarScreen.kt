package cl.corpaliv.albalab.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import cl.corpaliv.albalab.data.model.Producto
import cl.corpaliv.albalab.data.model.Programa
import cl.corpaliv.albalab.ui.components.TextoError
import cl.corpaliv.albalab.ui.components.Titulo
import cl.corpaliv.albalab.viewmodel.ContenidosViewModel

@Composable
fun ExplorarScreen(
    viewModel: ContenidosViewModel,
    onColaborar: () -> Unit
) {
    val context = LocalContext.current
    val programas by viewModel.programaList.collectAsState()
    val productos by viewModel.productoList.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()

    var busqueda by rememberSaveable { mutableStateOf("") }
    val termino = busqueda.trim()
    val mensajeError = error

    val programasFiltrados = programas.filter {
        coincide(termino, it.nombre, it.resumen, it.categoria?.nombre)
    }
    val productosFiltrados = productos.filter {
        coincide(termino, it.nombre, it.descripcion, it.categoria?.nombre, it.modalidadConsulta)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Titulo("Programas y servicios", "Datos reales del catálogo CORPALIV · Alba Lab.")
        }
        item {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar programa o servicio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        when {
            cargando && programas.isEmpty() && productos.isEmpty() ->
                item { Cargando("Cargando catálogo…") }

            mensajeError != null -> {
                item { TextoError(mensajeError) }
                item {
                    TextButton(onClick = viewModel::fetchTodo) { Text("Reintentar") }
                }
            }

            else -> {
                if (termino.isNotBlank()) {
                    item {
                        Text(
                            "${programasFiltrados.size + productosFiltrados.size} resultados para “$termino”",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                item { Seccion("Programas", programasFiltrados.size) }
                if (programasFiltrados.isEmpty()) {
                    item { Vacio(mensajeVacio(termino, "programas")) }
                } else {
                    items(programasFiltrados) { programa -> TarjetaPrograma(programa) }
                }

                item { Seccion("Productos y servicios", productosFiltrados.size) }
                if (productosFiltrados.isEmpty()) {
                    item { Vacio(mensajeVacio(termino, "productos")) }
                } else {
                    items(productosFiltrados) { producto -> TarjetaProducto(producto) }
                }
            }
        }

        item {
            OutlinedButton(onClick = {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://albalab.corpaliv.cl/"))
                )
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Abrir catálogo oficial en navegador")
            }
        }
        item {
            Button(onClick = onColaborar, modifier = Modifier.fillMaxWidth()) {
                Text("Registrar interés en colaborar")
            }
        }
    }
}

private fun coincide(termino: String, vararg textos: String?): Boolean =
    termino.isBlank() || textos.any { it?.contains(termino, ignoreCase = true) == true }

private fun mensajeVacio(termino: String, seccion: String): String =
    if (termino.isBlank()) "Aún no hay $seccion publicados."
    else "Sin resultados en $seccion."

@Composable
private fun Seccion(titulo: String, cantidad: Int) {
    Text(
        "$titulo ($cantidad)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun Cargando(texto: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Vacio(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun TarjetaPrograma(programa: Programa) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            programa.categoria?.nombre?.let { Etiqueta(it) }
            Text(programa.nombre, fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium)
            (programa.resumen ?: programa.descripcion)?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun TarjetaProducto(producto: Producto) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            producto.categoria?.nombre?.let { Etiqueta(it) }
            Text(producto.nombre, fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium)
            producto.descripcion?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

            val extra = listOfNotNull(
                producto.modalidadConsulta?.takeIf { it.isNotBlank() },
                if (!producto.disponible) "No disponible" else null
            ).joinToString(" · ")
            if (extra.isNotBlank()) {
                Text(extra, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Etiqueta(texto: String) {
    Text(
        texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold
    )
}
