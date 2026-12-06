package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiClient;
import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.config.UsuarioSesion;
import co.edu.univalle.frontend.model.Cancha;
import co.edu.univalle.frontend.model.Pago;
import co.edu.univalle.frontend.model.Reserva;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Controller
public class InicioController {

    private final ApiClient api;

    public InicioController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(required = false) String denegado, HttpSession session, Model model) {
        UsuarioSesion yo = Vistas.usuario(session);
        if (denegado != null) {
            model.addAttribute("mensajeError", "Esa sección es solo para administradores.");
        }
        try {
            List<Cancha> canchas = api.canchas(null);
            List<Reserva> reservas = api.reservas(yo.isAdmin() ? null : yo.id());
            List<Pago> pagos = api.pagos().stream()
                    .filter(p -> yo.isAdmin() || yo.id().equals(p.getUsuarioId()))
                    .toList();

            LocalDate hoy = LocalDate.now();
            List<Reserva> proximas = reservas.stream()
                    .filter(r -> !"CANCELADA".equals(r.getEstado()))
                    .filter(r -> !r.getFecha().isBefore(hoy))
                    .sorted(Comparator.comparing(Reserva::getFecha).thenComparing(Reserva::getHoraInicio))
                    .limit(5)
                    .toList();

            model.addAttribute("canchasActivas", canchas.stream().filter(Cancha::isActiva).count());
            model.addAttribute("totalReservas", reservas.size());
            model.addAttribute("pendientes", reservas.stream().filter(r -> "PENDIENTE".equals(r.getEstado())).count());
            model.addAttribute("totalPagado", pagos.stream().map(Pago::getValor).reduce(BigDecimal.ZERO, BigDecimal::add));
            model.addAttribute("proximas", proximas);
            if (yo.isAdmin()) {
                model.addAttribute("totalUsuarios", api.usuarios().size());
            }
        } catch (ApiException e) {
            Vistas.error(model, e);
            model.addAttribute("proximas", List.of());
        }
        return "inicio";
    }
}
