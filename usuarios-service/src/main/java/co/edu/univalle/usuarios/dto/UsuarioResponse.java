package co.edu.univalle.usuarios.dto;

import co.edu.univalle.usuarios.entity.Rol;
import co.edu.univalle.usuarios.entity.Usuario;

import java.time.LocalDateTime;

/** Lo que el API devuelve de un usuario. Nunca incluye la contraseña. */
public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String telefono,
        Rol rol,
        LocalDateTime creadoEn
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(),
                u.getTelefono(), u.getRol(), u.getCreadoEn());
    }
}
