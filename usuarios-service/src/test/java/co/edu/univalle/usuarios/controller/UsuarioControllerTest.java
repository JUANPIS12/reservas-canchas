package co.edu.univalle.usuarios.controller;

import co.edu.univalle.usuarios.dto.UsuarioResponse;
import co.edu.univalle.usuarios.entity.Rol;
import co.edu.univalle.usuarios.exception.ConflictoException;
import co.edu.univalle.usuarios.exception.CredencialesInvalidasException;
import co.edu.univalle.usuarios.exception.RecursoNoEncontradoException;
import co.edu.univalle.usuarios.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UsuarioService service;

    private static final String JSON_VALIDO = """
            {"nombre":"Ana","email":"ana@mail.com","telefono":"3001234567",
             "password":"secreto1","rol":"CLIENTE"}
            """;

    private final UsuarioResponse ana = new UsuarioResponse(
            1L, "Ana", "ana@mail.com", "3001234567", Rol.CLIENTE, LocalDateTime.now());

    @Test
    void post_valido_201() throws Exception {
        given(service.crear(any())).willReturn(ana);

        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/usuarios/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ana@mail.com"));
    }

    @Test
    void respuesta_noIncluyePassword() throws Exception {
        given(service.crear(any())).willReturn(ana);

        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void post_emailInvalido_400_conErrorDeCampo() throws Exception {
        String json = """
                {"nombre":"Ana","email":"no-es-email","password":"secreto1","rol":"CLIENTE"}
                """;

        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.email").exists());
    }

    @Test
    void post_rolInvalido_400() throws Exception {
        String json = """
                {"nombre":"Ana","email":"ana@mail.com","password":"secreto1","rol":"SUPER"}
                """;

        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void get_inexistente_404() throws Exception {
        given(service.obtener(99L)).willThrow(new RecursoNoEncontradoException("No existe el usuario con id 99"));

        mvc.perform(get("/usuarios/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe el usuario con id 99"));
    }

    @Test
    void put_emailDuplicado_409() throws Exception {
        given(service.actualizar(eq(2L), any())).willThrow(new ConflictoException("Ya existe otro usuario"));
        String json = """
                {"nombre":"Luis","email":"ana@mail.com","password":"","rol":"CLIENTE"}
                """;

        mvc.perform(put("/usuarios/2").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void delete_204() throws Exception {
        mvc.perform(delete("/usuarios/1"))
                .andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }

    @Test
    void delete_inexistente_404() throws Exception {
        willThrow(new RecursoNoEncontradoException("No existe")).given(service).eliminar(99L);

        mvc.perform(delete("/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void login_incorrecto_401() throws Exception {
        given(service.login(any())).willThrow(new CredencialesInvalidasException("Email o contraseña incorrectos"));
        String json = """
                {"email":"ana@mail.com","password":"mala"}
                """;

        mvc.perform(post("/usuarios/login").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
    }
}
