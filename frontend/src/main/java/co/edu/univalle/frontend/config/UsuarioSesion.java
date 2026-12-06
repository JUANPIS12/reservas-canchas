package co.edu.univalle.frontend.config;

import java.io.Serializable;

/** Usuario que inició sesión (se guarda en la HttpSession). */
public record UsuarioSesion(Long id, String nombre, String email, String rol) implements Serializable {

    public static final String ATRIBUTO = "usuarioSesion";

    public boolean isAdmin() {
        return "ADMIN".equals(rol);
    }

    public String getNombre() {
        return nombre;
    }

    public Long getId() {
        return id;
    }

    public String getRol() {
        return rol;
    }
}
