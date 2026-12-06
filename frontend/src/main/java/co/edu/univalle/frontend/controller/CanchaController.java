package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiClient;
import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.form.CanchaForm;
import co.edu.univalle.frontend.model.Cancha;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Listado para todos; crear, editar y eliminar solo ADMIN (ver SesionInterceptor). */
@Controller
@RequestMapping("/canchas")
public class CanchaController {

    private final ApiClient api;

    public CanchaController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        try {
            model.addAttribute("canchas", api.canchas(null));
        } catch (ApiException e) {
            Vistas.error(model, e);
            model.addAttribute("canchas", List.of());
        }
        return "canchas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        CanchaForm form = new CanchaForm();
        form.setActiva(true);
        form.setTipo("FUTBOL_5");
        model.addAttribute("form", form);
        return "canchas/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Cancha c = api.cancha(id);
            CanchaForm form = new CanchaForm();
            form.setId(c.getId());
            form.setNombre(c.getNombre());
            form.setTipo(c.getTipo());
            form.setPrecioHora(c.getPrecioHora());
            form.setDescripcion(c.getDescripcion());
            form.setActiva(c.isActiva());
            model.addAttribute("form", form);
            return "canchas/form";
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
            return "redirect:/canchas";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") CanchaForm form, Model model, RedirectAttributes ra) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("nombre", form.getNombre());
        datos.put("tipo", form.getTipo());
        datos.put("precioHora", form.getPrecioHora());
        datos.put("descripcion", Vistas.vacioANull(form.getDescripcion()));
        datos.put("activa", form.isActiva());
        try {
            if (form.getId() == null) {
                api.crearCancha(datos);
                Vistas.exito(ra, "Cancha creada correctamente");
            } else {
                api.actualizarCancha(form.getId(), datos);
                Vistas.exito(ra, "Cancha actualizada correctamente");
            }
            return "redirect:/canchas";
        } catch (ApiException e) {
            Vistas.error(model, e);
            return "canchas/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            api.eliminarCancha(id);
            Vistas.exito(ra, "Cancha eliminada");
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
        }
        return "redirect:/canchas";
    }
}
