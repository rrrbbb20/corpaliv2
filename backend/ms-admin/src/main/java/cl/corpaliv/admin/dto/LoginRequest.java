package cl.corpaliv.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "el email es obligatorio")
        @Email(message = "el email no tiene un formato válido")
        @Size(max = 160, message = "el email es demasiado largo")
        String email,

        @NotBlank(message = "la contraseña es obligatoria")
        @Size(min = 6, max = 100, message = "la contraseña debe tener entre 6 y 100 caracteres")
        String password) {
}
