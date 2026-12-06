package co.edu.univalle.frontend;

import co.edu.univalle.frontend.api.ApiClient;
import co.edu.univalle.frontend.config.SesionInterceptor;
import co.edu.univalle.frontend.config.UsuarioSesion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** El interceptor exige sesión y rol ADMIN donde corresponde. */
@WebMvcTest
@Import(SesionInterceptor.class)
class SeguridadTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ApiClient api;

    private MockHttpSession sesion(String rol) {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(UsuarioSesion.ATRIBUTO, new UsuarioSesion(2L, "Carlos", "carlos@mail.com", rol));
        return s;
    }

    @Test
    void sinSesion_redirigeAlLogin() throws Exception {
        mvc.perform(get("/reservas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void login_esPublico() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void cliente_noEntraAUsuarios() throws Exception {
        mvc.perform(get("/usuarios").session(sesion("CLIENTE")))
                .andExpect(redirectedUrl("/?denegado"));
    }

    @Test
    void cliente_noEditaCanchas() throws Exception {
        mvc.perform(get("/canchas/1/editar").session(sesion("CLIENTE")))
                .andExpect(redirectedUrl("/?denegado"));
    }

    @Test
    void admin_entraAUsuarios() throws Exception {
        mvc.perform(get("/usuarios").session(sesion("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("usuarios/lista"));
    }

    @Test
    void cliente_veSusReservas() throws Exception {
        mvc.perform(get("/reservas").session(sesion("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(view().name("reservas/lista"));
    }
}
