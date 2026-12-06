package co.edu.univalle.reservas.service;

import co.edu.univalle.reservas.dto.PagoRequest;
import co.edu.univalle.reservas.entity.Cancha;
import co.edu.univalle.reservas.entity.EstadoReserva;
import co.edu.univalle.reservas.entity.MetodoPago;
import co.edu.univalle.reservas.entity.Pago;
import co.edu.univalle.reservas.entity.Reserva;
import co.edu.univalle.reservas.entity.Usuario;
import co.edu.univalle.reservas.exception.ConflictoException;
import co.edu.univalle.reservas.repository.PagoRepository;
import co.edu.univalle.reservas.repository.ReservaRepository;
import co.edu.univalle.reservas.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock private PagoRepository pagoRepository;
    @Mock private ReservaRepository reservaRepository;
    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PagoService service;

    private final Usuario ana = new Usuario(1L, "Ana", "ana@mail.com");
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        reserva = new Reserva();
        reserva.setId(10L);
        reserva.setUsuario(ana);
        reserva.setCancha(new Cancha(1L, "Cancha 1"));
        reserva.setValorTotal(new BigDecimal("160000"));
        reserva.setEstado(EstadoReserva.PENDIENTE);
    }

    private PagoRequest pago(String valor) {
        return new PagoRequest(10L, 1L, new BigDecimal(valor), MetodoPago.NEQUI);
    }

    private void preparar(String yaPagado) {
        when(reservaRepository.findById(10L)).thenReturn(Optional.of(reserva));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(pagoRepository.totalPagado(10L)).thenReturn(new BigDecimal(yaPagado));
    }

    @Test
    void pagoParcial_reservaSiguePendiente() {
        preparar("0");
        when(pagoRepository.save(any(Pago.class))).thenAnswer(i -> i.getArgument(0));

        service.crear(pago("50000"));

        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
    }

    @Test
    void pagoQueCompletaElTotal_confirmaLaReserva() {
        preparar("100000");
        when(pagoRepository.save(any(Pago.class))).thenAnswer(i -> i.getArgument(0));

        service.crear(pago("60000"));

        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.CONFIRMADA);
    }

    @Test
    void pagoQueExcedeElSaldo_lanzaConflicto() {
        preparar("100000");

        assertThatThrownBy(() -> service.crear(pago("70000")))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("excede");
        verify(pagoRepository, never()).save(any());
    }

    @Test
    void pagarReservaCancelada_lanzaConflicto() {
        reserva.setEstado(EstadoReserva.CANCELADA);
        when(reservaRepository.findById(10L)).thenReturn(Optional.of(reserva));

        assertThatThrownBy(() -> service.crear(pago("10000")))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("cancelada");
    }

    @Test
    void eliminarPago_deReservaConfirmada_vuelveAPendiente() {
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        Pago p = new Pago();
        p.setId(3L);
        p.setReserva(reserva);
        when(pagoRepository.findById(3L)).thenReturn(Optional.of(p));

        service.eliminar(3L);

        verify(pagoRepository).delete(p);
        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.PENDIENTE);
    }
}
