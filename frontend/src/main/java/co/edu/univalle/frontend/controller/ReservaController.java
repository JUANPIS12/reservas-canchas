package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiClient;
import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.config.UsuarioSesion;
import co.edu.univalle.frontend.form.ReservaForm;
import co.edu.univalle.frontend.model.Reserva;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Clientes: ven y crean SUS reservas y pueden cancelarlas.
 * Administrador: ve todas, puede reservar a nombre de cualquier usuario, editar y eliminar.
 */
@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private static final List<String> HORAS_INICIO = horas(6, 22);
    private static final List<String> HORAS_FIN = horas(7, 23);

    private final ApiClient api;

    public ReservaController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        UsuarioSesion yo = Vistas.usuario(session);
        try {
            model.addAttribute("reservas", api.reservas(yo.isAdmin() ? null : yo.id()));
        } catch (ApiException e) {
            Vistas.error(model, e);
            model.addAttribute("reservas", List.of());
        }
        return "reservas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(HttpSession session, Model model) {
        ReservaForm form = new ReservaForm();
        form.setUsuarioId(Vistas.usuario(session).id());
        form.setFecha(LocalDate.now().plusDays(1));
        model.addAttribute("form", form);
        return formulario(session, model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes ra) {
        try {
            Reserva r = api.reserva(id);
            ReservaForm form = new ReservaForm();
            form.setId(r.getId());
            form.setUsuarioId(r.getUsuarioId());
            form.setCanchaId(r.getCanchaId());
            form.setFecha(r.getFecha());
            form.setHoraInicio(r.getHoraInicio());
            form.setHoraFin(r.getHoraFin());
            form.setEstado(r.getEstado());
            model.addAttribute("form", form);
            return formulario(session, model);
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
            return "redirect:/reservas";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") ReservaForm form, HttpSession session,
                          Model model, RedirectAttributes ra) {
        UsuarioSesion yo = Vistas.usuario(session);
        if (!yo.isAdmin()) {
            form.setUsuarioId(yo.id());   // un cliente solo reserva a su nombre
            form.setId(null);             // y no edita reservas existentes
            form.setEstado(null);
        }
        try {
            Map<String, Object> datos = datos(form);
            if (form.getId() == null) {
                Reserva r = api.crearReserva(datos);
                Vistas.exito(ra, "Reserva creada: " + r.getCanchaNombre() + " el "
                        + r.getFecha().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + " de " + Vistas.hora(r.getHoraInicio()) + " a " + Vistas.hora(r.getHoraFin())
                        + ". Valor: " + Vistas.pesos(r.getValorTotal()));
            } else {
                api.actualizarReserva(form.getId(), datos);
                Vistas.exito(ra, "Reserva actualizada correctamente");
            }
            return "redirect:/reservas";
        } catch (ApiException e) {
            Vistas.error(model, e);
            return formulario(session, model);
        }
    }

    /** El dueño de la reserva (o el admin) la puede cancelar. */
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        UsuarioSesion yo = Vistas.usuario(session);
        try {
            Reserva r = api.reserva(id);
            if (!yo.isAdmin() && !yo.id().equals(r.getUsuarioId())) {
                ra.addFlashAttribute("mensajeError", "Solo puedes cancelar tus propias reservas");
                return "redirect:/reservas";
            }
            ReservaForm form = new ReservaForm();
            form.setUsuarioId(r.getUsuarioId());
            form.setCanchaId(r.getCanchaId());
            form.setFecha(r.getFecha());
            form.setHoraInicio(r.getHoraInicio());
            form.setHoraFin(r.getHoraFin());
            form.setEstado("CANCELADA");
            api.actualizarReserva(id, datos(form));
            Vistas.exito(ra, "Reserva cancelada");
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
        }
        return "redirect:/reservas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            api.eliminarReserva(id);
            Vistas.exito(ra, "Reserva eliminada (junto con sus pagos)");
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
        }
        return "redirect:/reservas";
    }

    private String formulario(HttpSession session, Model model) {
        model.addAttribute("horasInicio", HORAS_INICIO);
        model.addAttribute("horasFin", HORAS_FIN);
        try {
            model.addAttribute("canchas", api.canchas(true));
            if (Vistas.usuario(session).isAdmin()) {
                model.addAttribute("usuarios", api.usuarios());
            }
        } catch (ApiException e) {
            Vistas.error(model, e);
            model.addAttribute("canchas", List.of());
            model.addAttribute("usuarios", List.of());
        }
        return "reservas/form";
    }

    private static Map<String, Object> datos(ReservaForm f) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("usuarioId", f.getUsuarioId());
        datos.put("canchaId", f.getCanchaId());
        datos.put("fecha", f.getFecha() == null ? null : f.getFecha().toString());
        datos.put("horaInicio", f.getHoraInicio() == null ? null : f.getHoraInicio().toString());
        datos.put("horaFin", f.getHoraFin() == null ? null : f.getHoraFin().toString());
        datos.put("estado", Vistas.vacioANull(f.getEstado()));
        return datos;
    }

    private static List<String> horas(int desde, int hasta) {
        List<String> lista = new ArrayList<>();
        for (int h = desde; h <= hasta; h++) {
            lista.add(String.format("%02d:00", h));
        }
        return lista;
    }
}
