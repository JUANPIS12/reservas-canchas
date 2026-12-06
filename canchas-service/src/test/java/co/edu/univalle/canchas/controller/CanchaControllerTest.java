package co.edu.univalle.canchas.controller;

import co.edu.univalle.canchas.dto.CanchaResponse;
import co.edu.univalle.canchas.entity.TipoCancha;
import co.edu.univalle.canchas.exception.ConflictoException;
import co.edu.univalle.canchas.exception.RecursoNoEncontradoException;
import co.edu.univalle.canchas.service.CanchaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CanchaController.class)
class CanchaControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CanchaService service;

    private final CanchaResponse cancha = new CanchaResponse(
            1L, "Cancha 1", TipoCancha.FUTBOL_5, new BigDecimal("80000.00"), "Grama sintética", true);

    private static final String JSON_VALIDO = """
            {"nombre":"Cancha 1","tipo":"FUTBOL_5","precioHora":80000,"descripcion":"Grama sintética"}
            """;

    @Test
    void post_valido_201() throws Exception {
        given(service.crear(any())).willReturn(cancha);

        mvc.perform(post("/canchas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/canchas/1"))
                .andExpect(jsonPath("$.tipo").value("FUTBOL_5"));
    }

    @Test
    void post_precioNegativo_400() throws Exception {
        String json = """
                {"nombre":"Cancha 1","tipo":"FUTBOL_5","precioHora":-5}
                """;

        mvc.perform(post("/canchas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.precioHora").exists());
    }

    @Test
    void post_precioTexto_400() throws Exception {
        String json = """
                {"nombre":"Cancha 1","tipo":"FUTBOL_5","precioHora":"caro"}
                """;

        mvc.perform(post("/canchas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_tipoInvalido_400() throws Exception {
        String json = """
                {"nombre":"Cancha 1","tipo":"BALONCESTO","precioHora":50000}
                """;

        mvc.perform(post("/canchas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_nombreRepetido_409() throws Exception {
        given(service.crear(any())).willThrow(new ConflictoException("Ya existe una cancha llamada Cancha 1"));

        mvc.perform(post("/canchas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void get_filtroActivas() throws Exception {
        given(service.listar(true)).willReturn(List.of(cancha));

        mvc.perform(get("/canchas").param("activa", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Cancha 1"));
    }

    @Test
    void get_inexistente_404() throws Exception {
        given(service.obtener(99L)).willThrow(new RecursoNoEncontradoException("No existe la cancha con id 99"));

        mvc.perform(get("/canchas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_204() throws Exception {
        mvc.perform(delete("/canchas/1"))
                .andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }
}
