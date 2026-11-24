package cl.corpaliv.albalab.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import cl.corpaliv.albalab.ui.components.CuerpoPantalla
import cl.corpaliv.albalab.ui.components.TextoError
import cl.corpaliv.albalab.ui.components.Titulo
import cl.corpaliv.albalab.util.RegistroDatos

@Composable
fun RegistroScreen(
    error: String?,
    errores: Map<String, String>,
    cargando: Boolean,
    onRegistrar: (RegistroDatos) -> Unit,
    onEditar: () -> Unit
) {
    var datos by remember { mutableStateOf(RegistroDatos()) }
    fun editar(nuevos: RegistroDatos) {
        datos = nuevos
        onEditar()
    }

    CuerpoPantalla {
        Titulo(
            "Crear cuenta",
            "Regístrate como colaborador para enviar y seguir tus solicitudes."
        )
        TextoError(error)

        OutlinedTextField(
            datos.nombre,
            onValueChange = { editar(datos.copy(nombre = it)) },
            label = { Text("Nombre completo") },
            isError = errores.containsKey("nombre"),
            supportingText = { TextoError(errores["nombre"]) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            datos.correo,
            onValueChange = { editar(datos.copy(correo = it)) },
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = errores.containsKey("correo"),
            supportingText = { TextoError(errores["correo"]) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            datos.clave,
            onValueChange = { editar(datos.copy(clave = it)) },
            label = { Text("Contraseña (mínimo 8 caracteres)") },
            visualTransformation = PasswordVisualTransformation(),
            isError = errores.containsKey("clave"),
            supportingText = { TextoError(errores["clave"]) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            datos.confirmar,
            onValueChange = { editar(datos.copy(confirmar = it)) },
            label = { Text("Repetir contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            isError = errores.containsKey("confirmar"),
            supportingText = { TextoError(errores["confirmar"]) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onRegistrar(datos) },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (cargando) CircularProgressIndicator() else Text("Crear mi cuenta")
        }
    }
}
