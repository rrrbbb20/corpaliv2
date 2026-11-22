package cl.corpaliv.admin.dto;

import cl.corpaliv.admin.model.Usuario;

import java.time.Instant;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String rol,
        boolean activo,
        Instant fechaCreacion) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol().name(),
                usuario.isActivo(),
                usuario.getFechaCreacion());
    }
}
