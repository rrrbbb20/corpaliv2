package cl.corpaliv.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Registro público de colaboradores. El rol siempre es COLABORADOR:
 * no se acepta desde el cliente para evitar escaladas de privilegios.
 */
public record RegistroRequest(
        @NotBlank(message = "el nombre es obligatorio")
        @Size(max = 120, message = "el nombre no puede superar 120 caracteres")
        String nombre,

        @NotBlank(message = "el email es obligatorio")
        @Email(message = "el email no tiene un formato válido")
        @Size(max = 160, message = "el email es demasiado largo")
        String email,

        @NotBlank(message = "la contraseña es obligatoria")
        @Size(min = 8, max = 100, message = "la contraseña debe tener entre 8 y 100 caracteres")
        String password) {
}
