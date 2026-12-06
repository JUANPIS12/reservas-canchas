package co.edu.univalle.frontend.controller;

import co.edu.univalle.frontend.api.ApiClient;
import co.edu.univalle.frontend.api.ApiException;
import co.edu.univalle.frontend.config.UsuarioSesion;
import co.edu.univalle.frontend.form.LoginForm;
import co.edu.univalle.frontend.form.UsuarioForm;
import co.edu.univalle.frontend.model.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class AuthController {

    private final ApiClient api;

    public AuthController(ApiClient api) {
        this.api = api;
    }

    @GetMapping("/login")
    public String login(HttpSession session, Model model) {
        if (Vistas.usuario(session) != null) {
            return "redirect:/";
        }
        model.addAttribute("form", new LoginForm());
        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@ModelAttribute("form") LoginForm form, HttpSession session, Model model) {
        try {
            Usuario u = api.login(form.getEmail(), form.getPassword());
            iniciar(session, u);
            return "redirect:/";
        } catch (ApiException e) {
            Vistas.error(model, e);
            return "login";
        }
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session, RedirectAttributes ra) {
        session.invalidate();
        Vistas.exito(ra, "Cerraste sesión correctamente");
        return "redirect:/login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("form", new UsuarioForm());
        return "registro";
    }

    /** Formulario público de registro: crea un usuario con rol CLIENTE e inicia sesión. */
    @PostMapping("/registro")
    public String registrar(@ModelAttribute("form") UsuarioForm form, HttpSession session,
                            Model model, RedirectAttributes ra) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("nombre", form.getNombre());
        datos.put("email", form.getEmail());
        datos.put("telefono", Vistas.vacioANull(form.getTelefono()));
        datos.put("password", form.getPassword());
        datos.put("rol", "CLIENTE");
        try {
            Usuario u = api.crearUsuario(datos);
            iniciar(session, u);
            Vistas.exito(ra, "¡Bienvenido, " + u.getNombre() + "! Tu cuenta fue creada.");
            return "redirect:/";
        } catch (ApiException e) {
            Vistas.error(model, e);
            return "registro";
        }
    }

    private void iniciar(HttpSession session, Usuario u) {
        session.setAttribute(UsuarioSesion.ATRIBUTO,
                new UsuarioSesion(u.getId(), u.getNombre(), u.getEmail(), u.getRol()));
    }
}
