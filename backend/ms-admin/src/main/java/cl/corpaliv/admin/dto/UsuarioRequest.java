package cl.corpaliv.admin.dto;

import cl.corpaliv.admin.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Se usa para crear y para actualizar: en la actualización la contraseña es opcional. */
public record UsuarioRequest(
        @NotBlank(message = "el nombre es obligatorio")
        @Size(max = 120, message = "el nombre no puede superar 120 caracteres")
        String nombre,

        @NotBlank(message = "el email es obligatorio")
        @Email(message = "el email no tiene un formato válido")
        @Size(max = 160, message = "el email es demasiado largo")
        String email,

        @Size(min = 8, max = 100, message = "la contraseña debe tener entre 8 y 100 caracteres")
        String password,

        @NotNull(message = "el rol es obligatorio")
        Rol rol) {
}
