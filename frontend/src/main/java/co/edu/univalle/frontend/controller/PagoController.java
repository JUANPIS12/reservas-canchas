package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiClient;
import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.config.UsuarioSesion;
import co.edu.univalle.frontend.form.PagoForm;
import co.edu.univalle.frontend.model.Pago;
import co.edu.univalle.frontend.model.Reserva;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/pagos")
public class PagoController {

    private final ApiClient api;

    public PagoController(ApiClient api) {
        this.api = api;
    }

    /** Reserva que se puede pagar, con su saldo pendiente (para el &lt;select&gt;). */
    public static class OpcionReserva {
        private final Long id;
        private final String etiqueta;
        private final BigDecimal saldo;

        public OpcionReserva(Long id, String etiqueta, BigDecimal saldo) {
            this.id = id;
            this.etiqueta = etiqueta;
            this.saldo = saldo;
        }

        public Long getId() { return id; }
        public String getEtiqueta() { return etiqueta; }
        public BigDecimal getSaldo() { return saldo; }
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        UsuarioSesion yo = Vistas.usuario(session);
        try {
            List<Pago> pagos = api.pagos().stream()
                    .filter(p -> yo.isAdmin() || yo.id().equals(p.getUsuarioId()))
                    .toList();
            model.addAttribute("pagos", pagos);
            model.addAttribute("total", pagos.stream().map(Pago::getValor).reduce(BigDecimal.ZERO, BigDecimal::add));
        } catch (ApiException e) {
            Vistas.error(model, e);
            model.addAttribute("pagos", List.of());
            model.addAttribute("total", BigDecimal.ZERO);
        }
        return "pagos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) Long reservaId, HttpSession session, Model model) {
        PagoForm form = new PagoForm();
        form.setReservaId(reservaId);
        form.setMetodo("NEQUI");
        model.addAttribute("form", form);
        List<OpcionReserva> opciones = opciones(session, model);
        opciones.stream().filter(o -> o.getId().equals(reservaId)).findFirst()
                .ifPresent(o -> form.setValor(o.getSaldo().setScale(0, java.math.RoundingMode.HALF_UP)));
        return "pagos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") PagoForm form, HttpSession session,
                          Model model, RedirectAttributes ra) {
        UsuarioSesion yo = Vistas.usuario(session);
        try {
            if (form.getReservaId() == null) {
                throw new ApiException(400, "Selecciona la reserva que vas a pagar", List.of());
            }
            Reserva r = api.reserva(form.getReservaId());
            if (!yo.isAdmin() && !yo.id().equals(r.getUsuarioId())) {
                throw new ApiException(403, "Solo puedes pagar tus propias reservas", List.of());
            }
            Map<String, Object> datos = new LinkedHashMap<>();
            datos.put("reservaId", r.getId());
            datos.put("usuarioId", r.getUsuarioId());   // el pago queda a nombre del dueño de la reserva
            datos.put("valor", form.getValor());
            datos.put("metodo", form.getMetodo());
            api.crearPago(datos);
            Vistas.exito(ra, "Pago registrado por " + Vistas.pesos(form.getValor()));
            return "redirect:/pagos";
        } catch (ApiException e) {
            Vistas.error(model, e);
            opciones(session, model);
            return "pagos/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            api.eliminarPago(id);
            Vistas.exito(ra, "Pago eliminado");
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
        }
        return "redirect:/pagos";
    }

    /** Reservas PENDIENTES (del cliente, o todas si es admin) con saldo por pagar. */
    private List<OpcionReserva> opciones(HttpSession session, Model model) {
        UsuarioSesion yo = Vistas.usuario(session);
        List<OpcionReserva> opciones = List.of();
        try {
            Map<Long, BigDecimal> pagado = api.pagos().stream().collect(Collectors.groupingBy(
                    Pago::getReservaId, Collectors.reducing(BigDecimal.ZERO, Pago::getValor, BigDecimal::add)));
            opciones = api.reservas(yo.isAdmin() ? null : yo.id()).stream()
                    .filter(r -> "PENDIENTE".equals(r.getEstado()))
                    .map(r -> {
                        BigDecimal saldo = r.getValorTotal().subtract(pagado.getOrDefault(r.getId(), BigDecimal.ZERO));
                        String etiqueta = "#" + r.getId() + " · " + r.getCanchaNombre() + " · "
                                + r.getFecha().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                + " " + Vistas.hora(r.getHoraInicio()) + "-" + Vistas.hora(r.getHoraFin())
                                + (yo.isAdmin() ? " · " + r.getUsuarioNombre() : "")
                                + " · saldo " + Vistas.pesos(saldo);
                        return new OpcionReserva(r.getId(), etiqueta, saldo);
                    })
                    .filter(o -> o.getSaldo().signum() > 0)
                    .toList();
        } catch (ApiException e) {
            Vistas.error(model, e);
        }
        model.addAttribute("reservas", opciones);
        return opciones;
    }
}
