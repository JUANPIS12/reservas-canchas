package co.edu.univalle.frontend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos que necesitan todas las vistas (menú, usuario actual). */
@ControllerAdvice
public class ModeloGlobal {

    @ModelAttribute("usuarioActual")
    public UsuarioSesion usuarioActual(HttpSession session) {
        return (UsuarioSesion) session.getAttribute(UsuarioSesion.ATRIBUTO);
    }

    @ModelAttribute("rutaActual")
    public String rutaActual(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
