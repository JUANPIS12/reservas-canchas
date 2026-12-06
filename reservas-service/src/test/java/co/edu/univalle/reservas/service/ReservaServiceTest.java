package co.edu.univalle.reservas.service;

import co.edu.univalle.reservas.client.CanchaClient;
import co.edu.univalle.reservas.client.CanchaInfo;
import co.edu.univalle.reservas.dto.ReservaRequest;
import co.edu.univalle.reservas.dto.ReservaResponse;
import co.edu.univalle.reservas.entity.Cancha;
import co.edu.univalle.reservas.entity.EstadoReserva;
import co.edu.univalle.reservas.entity.Reserva;
import co.edu.univalle.reservas.entity.Usuario;
import co.edu.univalle.reservas.exception.ConflictoException;
import co.edu.univalle.reservas.exception.RecursoNoEncontradoException;
import co.edu.univalle.reservas.exception.ReglaNegocioException;
import co.edu.univalle.reservas.repository.CanchaRepository;
import co.edu.univalle.reservas.repository.PagoRepository;
import co.edu.univalle.reservas.repository.ReservaRepository;
import co.edu.univalle.reservas.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock private ReservaRepository reservaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CanchaRepository canchaRepository;
    @Mock private PagoRepository pagoRepository;
    @Mock private CanchaClient canchaClient;

    private ReservaService service;

    private static final LocalDate MANANA = LocalDate.now().plusDays(1);
    private final Usuario ana = new Usuario(1L, "Ana", "ana@mail.com");
    private final Cancha cancha = new Cancha(1L, "Cancha 1");

    @BeforeEach
    void setUp() {
        service = new ReservaService(reservaRepository, usuarioRepository, canchaRepository,
                pagoRepository, canchaClient, "06:00", "23:00");
    }

    private ReservaRequest req(int inicio, int fin) {
        return new ReservaRequest(1L, 1L, MANANA, LocalTime.of(inicio, 0), LocalTime.of(fin, 0), null);
    }

    private void canchaActiva(boolean activa) {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(canchaClient.obtener(1L)).thenReturn(
                new CanchaInfo(1L, "Cancha 1", "FUTBOL_5", new BigDecimal("80000"), null, activa));
    }

    @Test
    void crear_calculaValorConPrecioDeCanchasService() {
        canchaActiva(true);
        when(reservaRepository.existeCruce(eq(1L), eq(MANANA), any(), any(), eq(-1L))).thenReturn(false);
        when(canchaRepository.findById(1L)).thenReturn(Optional.of(cancha));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(i -> i.getArgument(0));

        ReservaResponse r = service.crear(req(8, 10));

        assertThat(r.valorTotal()).isEqualByComparingTo("160000"); // 2 horas x 80.000
        assertThat(r.estado()).isEqualTo(EstadoReserva.PENDIENTE);
        assertThat(r.canchaNombre()).isEqualTo("Cancha 1");
    }

    @Test
    void crear_horarioCruzado_lanzaConflicto() {
        canchaActiva(true);
        when(reservaRepository.existeCruce(eq(1L), eq(MANANA), any(), any(), eq(-1L))).thenReturn(true);

        assertThatThrownBy(() -> service.crear(req(8, 10)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("ya está reservada");
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crear_canchaInactiva_lanzaConflicto() {
        canchaActiva(false);

        assertThatThrownBy(() -> service.crear(req(8, 10)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("no está disponible");
    }

    @Test
    void crear_finAntesDeInicio_lanzaReglaNegocio() {
        assertThatThrownBy(() -> service.crear(req(10, 8)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void crear_horaNoCompleta_lanzaReglaNegocio() {
        ReservaRequest r = new ReservaRequest(1L, 1L, MANANA, LocalTime.of(8, 30), LocalTime.of(10, 0), null);

        assertThatThrownBy(() -> service.crear(r))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("horas completas");
    }

    @Test
    void crear_fueraDeHorarioDeAtencion_lanzaReglaNegocio() {
        assertThatThrownBy(() -> service.crear(req(5, 7)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("horario de atención");
    }

    @Test
    void crear_fechaPasada_lanzaReglaNegocio() {
        ReservaRequest r = new ReservaRequest(1L, 1L, LocalDate.now().minusDays(1),
                LocalTime.of(8, 0), LocalTime.of(10, 0), null);

        assertThatThrownBy(() -> service.crear(r))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void crear_usuarioInexistente_lanzaNoEncontrado() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(req(8, 10)))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void actualizar_excluyeLaPropiaReservaDelCruce() {
        Reserva existente = new Reserva();
        existente.setId(5L);
        when(reservaRepository.findById(5L)).thenReturn(Optional.of(existente));
        canchaActiva(true);
        when(reservaRepository.existeCruce(eq(1L), eq(MANANA), any(), any(), eq(5L))).thenReturn(false);
        when(canchaRepository.findById(1L)).thenReturn(Optional.of(cancha));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(i -> i.getArgument(0));

        ReservaResponse r = service.actualizar(5L, req(9, 12));

        assertThat(r.valorTotal()).isEqualByComparingTo("240000"); // 3 horas
    }

    @Test
    void actualizar_aCancelada_noValidaCruce() {
        Reserva existente = new Reserva();
        existente.setId(5L);
        when(reservaRepository.findById(5L)).thenReturn(Optional.of(existente));
        canchaActiva(false);
        when(canchaRepository.findById(1L)).thenReturn(Optional.of(cancha));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(i -> i.getArgument(0));

        ReservaRequest cancelar = new ReservaRequest(1L, 1L, MANANA,
                LocalTime.of(8, 0), LocalTime.of(10, 0), EstadoReserva.CANCELADA);
        ReservaResponse r = service.actualizar(5L, cancelar);

        assertThat(r.estado()).isEqualTo(EstadoReserva.CANCELADA);
        verify(reservaRepository, never()).existeCruce(anyLong(), any(), any(), any(), anyLong());
    }

    @Test
    void eliminar_borraPrimeroLosPagos() {
        Reserva existente = new Reserva();
        existente.setId(5L);
        when(reservaRepository.findById(5L)).thenReturn(Optional.of(existente));

        service.eliminar(5L);

        verify(pagoRepository).eliminarPorReserva(5L);
        verify(reservaRepository).delete(existente);
    }
}
