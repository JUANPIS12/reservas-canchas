package co.edu.univalle.reservas.controller;

import co.edu.univalle.reservas.dto.PagoResponse;
import co.edu.univalle.reservas.entity.MetodoPago;
import co.edu.univalle.reservas.exception.ConflictoException;
import co.edu.univalle.reservas.service.PagoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PagoController.class)
class PagoControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PagoService service;

    private static final String JSON_VALIDO = """
            {"reservaId":1,"usuarioId":1,"valor":50000,"metodo":"NEQUI"}
            """;

    @Test
    void post_valido_201() throws Exception {
        given(service.crear(any())).willReturn(new PagoResponse(1L, 1L, 1L, "Ana",
                new BigDecimal("50000"), MetodoPago.NEQUI, LocalDateTime.now()));

        mvc.perform(post("/pagos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.metodo").value("NEQUI"));
    }

    @Test
    void post_valorCero_400() throws Exception {
        String json = """
                {"reservaId":1,"usuarioId":1,"valor":0,"metodo":"NEQUI"}
                """;

        mvc.perform(post("/pagos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.valor").exists());
    }

    @Test
    void post_metodoInvalido_400() throws Exception {
        String json = """
                {"reservaId":1,"usuarioId":1,"valor":50000,"metodo":"BITCOIN"}
                """;

        mvc.perform(post("/pagos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_excedeSaldo_409() throws Exception {
        given(service.crear(any())).willThrow(new ConflictoException("El pago excede el saldo pendiente"));

        mvc.perform(post("/pagos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void delete_204() throws Exception {
        mvc.perform(delete("/pagos/1"))
                .andExpect(status().isNoContent());
    }
}
