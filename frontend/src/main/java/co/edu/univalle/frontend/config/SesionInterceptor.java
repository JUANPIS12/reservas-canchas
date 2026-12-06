package co.edu.univalle.frontend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.regex.Pattern;

/**
 * Exige sesión iniciada para todas las páginas (menos login y registro)
 * y rol ADMIN para las rutas de administración.
 */
@Component
public class SesionInterceptor implements HandlerInterceptor {

    private static final Pattern SOLO_ADMIN = Pattern.compile(
            "^/usuarios.*"
            + "|^/canchas/(nueva|guardar|\\d+/(editar|eliminar)).*"
            + "|^/reservas/\\d+/(editar|eliminar).*"
            + "|^/pagos/\\d+/eliminar.*");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        UsuarioSesion usuario = session == null ? null
                : (UsuarioSesion) session.getAttribute(UsuarioSesion.ATRIBUTO);

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        if (SOLO_ADMIN.matcher(ruta).matches() && !usuario.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/?denegado");
            return false;
        }
        return true;
    }
}
