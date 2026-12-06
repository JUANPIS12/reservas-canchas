package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.config.UsuarioSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Utilidades compartidas por los controladores. */
final class Vistas {

    private Vistas() {
    }

    static UsuarioSesion usuario(HttpSession session) {
        return (UsuarioSesion) session.getAttribute(UsuarioSesion.ATRIBUTO);
    }

    static void error(Model model, ApiException e) {
        model.addAttribute("mensajeError", e.getMessage());
        model.addAttribute("errores", e.getDetalles());
    }

    static void errorFlash(RedirectAttributes ra, ApiException e) {
        ra.addFlashAttribute("mensajeError", e.getMessage());
        ra.addFlashAttribute("errores", e.getDetalles());
    }

    static void exito(RedirectAttributes ra, String mensaje) {
        ra.addFlashAttribute("mensajeExito", mensaje);
    }

    static String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
