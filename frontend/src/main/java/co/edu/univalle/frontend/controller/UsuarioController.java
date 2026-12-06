package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiClient;
import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.form.UsuarioForm;
import co.edu.univalle.frontend.model.Usuario;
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

/** Gestión de usuarios (solo ADMIN, ver SesionInterceptor). */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final ApiClient api;

    public UsuarioController(ApiClient api) {
        this.api = api;
    }

    @GetMapping
    public String listar(Model model) {
        try {
            model.addAttribute("usuarios", api.usuarios());
        } catch (ApiException e) {
            Vistas.error(model, e);
            model.addAttribute("usuarios", List.of());
        }
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        UsuarioForm form = new UsuarioForm();
        form.setRol("CLIENTE");
        model.addAttribute("form", form);
        return "usuarios/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Usuario u = api.usuario(id);
            UsuarioForm form = new UsuarioForm();
            form.setId(u.getId());
            form.setNombre(u.getNombre());
            form.setEmail(u.getEmail());
            form.setTelefono(u.getTelefono());
            form.setRol(u.getRol());
            model.addAttribute("form", form);
            return "usuarios/form";
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
            return "redirect:/usuarios";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") UsuarioForm form, Model model, RedirectAttributes ra) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("nombre", form.getNombre());
        datos.put("email", form.getEmail());
        datos.put("telefono", Vistas.vacioANull(form.getTelefono()));
        datos.put("password", form.getId() == null ? form.getPassword() : Vistas.vacioANull(form.getPassword()));
        datos.put("rol", form.getRol());
        try {
            if (form.getId() == null) {
                api.crearUsuario(datos);
                Vistas.exito(ra, "Usuario creado correctamente");
            } else {
                api.actualizarUsuario(form.getId(), datos);
                Vistas.exito(ra, "Usuario actualizado correctamente");
            }
            return "redirect:/usuarios";
        } catch (ApiException e) {
            Vistas.error(model, e);
            return "usuarios/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            api.eliminarUsuario(id);
            Vistas.exito(ra, "Usuario eliminado");
        } catch (ApiException e) {
            Vistas.errorFlash(ra, e);
        }
        return "redirect:/usuarios";
    }
}
