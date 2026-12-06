package co.edu.univalle.usuarios.dto;

import co.edu.univalle.usuarios.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos para editar un usuario. Si password viene vacío o null, se conserva la anterior. */
public record UsuarioUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 150)
        String email,

        @Size(max = 20, message = "El teléfono admite máximo 20 caracteres")
        String telefono,

        // Vacía = no cambiar; si se envía, mínimo 6 caracteres
        @Pattern(regexp = "^$|^.{6,}$", message = "La contraseña debe tener mínimo 6 caracteres")
        String password,

        @NotNull(message = "El rol es obligatorio")
        Rol rol
) {
}
