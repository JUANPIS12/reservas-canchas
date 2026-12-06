package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.config.UsuarioSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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

    /** 80000.00 -> "$80.000" (formato colombiano). */
    static String pesos(BigDecimal valor) {
        if (valor == null) {
            return "$0";
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return "$" + new DecimalFormat("#,##0", simbolos).format(valor);
    }

    /** 08:00:00 -> "08:00". */
    static String hora(LocalTime hora) {
        return hora == null ? "" : hora.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    static String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
