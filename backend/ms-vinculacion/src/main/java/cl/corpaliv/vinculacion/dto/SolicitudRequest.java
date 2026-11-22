package cl.corpaliv.vinculacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SolicitudRequest(
        @NotBlank(message = "el nombre de contacto es obligatorio")
        @Size(max = 120, message = "el nombre no puede superar 120 caracteres")
        String nombreContacto,

        @Size(max = 150, message = "la organización no puede superar 150 caracteres")
        String organizacion,

        @Email(message = "el email no tiene un formato válido")
        @Size(max = 150, message = "el email no puede superar 150 caracteres")
        String email,

        @Size(max = 30, message = "el teléfono no puede superar 30 caracteres")
        String telefono,

        @NotNull(message = "el tipo de colaboración es obligatorio")
        Long tipoColaboracionId,

        Long programaId,

        Long productoId,

        @Size(max = 2000, message = "el mensaje no puede superar 2000 caracteres")
        String mensaje,

        boolean aceptaPrivacidad) {
}
