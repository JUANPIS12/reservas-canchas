package co.edu.univalle.reservas.controller;

import co.edu.univalle.reservas.dto.ReservaResponse;
import co.edu.univalle.reservas.entity.EstadoReserva;
import co.edu.univalle.reservas.exception.ConflictoException;
import co.edu.univalle.reservas.exception.RecursoNoEncontradoException;
import co.edu.univalle.reservas.exception.ReglaNegocioException;
import co.edu.univalle.reservas.exception.ServicioNoDisponibleException;
import co.edu.univalle.reservas.service.ReservaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReservaService service;

    private static final String JSON_VALIDO = """
            {"usuarioId":1,"canchaId":1,"fecha":"2030-01-15","horaInicio":"08:00","horaFin":"10:00"}
            """;

    private final ReservaResponse reserva = new ReservaResponse(1L, 1L, "Ana", 1L, "Cancha 1",
            LocalDate.of(2030, 1, 15), LocalTime.of(8, 0), LocalTime.of(10, 0),
            new BigDecimal("160000"), EstadoReserva.PENDIENTE, LocalDateTime.now());

    @Test
    void post_valido_201() throws Exception {
        given(service.crear(any())).willReturn(reserva);

        mvc.perform(post("/reservas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/reservas/1"))
                .andExpect(jsonPath("$.canchaNombre").value("Cancha 1"))
                .andExpect(jsonPath("$.valorTotal").value(160000));
    }

    @Test
    void post_sinCampos_400() throws Exception {
        mvc.perform(post("/reservas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.usuarioId").exists())
                .andExpect(jsonPath("$.errores.fecha").exists());
    }

    @Test
    void post_fechaMalEscrita_400() throws Exception {
        String json = """
                {"usuarioId":1,"canchaId":1,"fecha":"15/01/2030","horaInicio":"08:00","horaFin":"10:00"}
                """;

        mvc.perform(post("/reservas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_horarioOcupado_409() throws Exception {
        given(service.crear(any())).willThrow(new ConflictoException("La cancha Cancha 1 ya está reservada"));

        mvc.perform(post("/reservas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("La cancha Cancha 1 ya está reservada"));
    }

    @Test
    void post_reglaDeHorario_400() throws Exception {
        given(service.crear(any())).willThrow(new ReglaNegocioException("El horario de atención es de 06:00 a 23:00"));

        mvc.perform(post("/reservas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_canchasServiceCaido_503() throws Exception {
        given(service.crear(any())).willThrow(new ServicioNoDisponibleException("El servicio de canchas no está disponible"));

        mvc.perform(post("/reservas").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void get_filtroPorCanchaYFecha() throws Exception {
        given(service.listar(1L, LocalDate.of(2030, 1, 15), null)).willReturn(List.of(reserva));

        mvc.perform(get("/reservas").param("canchaId", "1").param("fecha", "2030-01-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void get_inexistente_404() throws Exception {
        given(service.obtener(99L)).willThrow(new RecursoNoEncontradoException("No existe la reserva con id 99"));

        mvc.perform(get("/reservas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_204() throws Exception {
        mvc.perform(delete("/reservas/1"))
                .andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }
}
