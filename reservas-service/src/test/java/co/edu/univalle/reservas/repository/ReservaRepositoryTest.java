package co.edu.univalle.reservas.repository;

import co.edu.univalle.reservas.entity.Cancha;
import co.edu.univalle.reservas.entity.EstadoReserva;
import co.edu.univalle.reservas.entity.MetodoPago;
import co.edu.univalle.reservas.entity.Pago;
import co.edu.univalle.reservas.entity.Reserva;
import co.edu.univalle.reservas.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ReservaRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private PagoRepository pagoRepository;

    private static final LocalDate FECHA = LocalDate.of(2030, 1, 15);
    private Usuario usuario;
    private Cancha cancha;
    private Reserva de8a10;

    @BeforeEach
    void setUp() {
        usuario = em.persist(new Usuario(1L, "Ana", "ana@mail.com"));
        cancha = em.persist(new Cancha(1L, "Cancha 1"));
        de8a10 = reservaRepository.save(reserva(8, 10, EstadoReserva.PENDIENTE));
    }

    private Reserva reserva(int inicio, int fin, EstadoReserva estado) {
        Reserva r = new Reserva();
        r.setUsuario(usuario);
        r.setCancha(cancha);
        r.setFecha(FECHA);
        r.setHoraInicio(LocalTime.of(inicio, 0));
        r.setHoraFin(LocalTime.of(fin, 0));
        r.setValorTotal(new BigDecimal("160000"));
        r.setEstado(estado);
        return r;
    }

    private boolean cruza(int inicio, int fin, Long excluirId) {
        return reservaRepository.existeCruce(cancha.getId(), FECHA,
                LocalTime.of(inicio, 0), LocalTime.of(fin, 0), excluirId);
    }

    @Test
    void guardar_conLlavesForaneas_asignaCreadoEn() {
        assertThat(de8a10.getId()).isNotNull();
        assertThat(de8a10.getCreadoEn()).isNotNull();
        assertThat(de8a10.getUsuario().getNombre()).isEqualTo("Ana");
    }

    @Test
    void existeCruce_horarioQueSeSolapa() {
        assertThat(cruza(9, 11, -1L)).isTrue();   // se monta encima
        assertThat(cruza(7, 9, -1L)).isTrue();    // empieza antes y termina adentro
        assertThat(cruza(8, 10, -1L)).isTrue();   // exactamente igual
    }

    @Test
    void existeCruce_horariosPegadosNoSeCruzan() {
        assertThat(cruza(10, 12, -1L)).isFalse(); // empieza justo cuando termina la otra
        assertThat(cruza(6, 8, -1L)).isFalse();   // termina justo cuando empieza la otra
    }

    @Test
    void existeCruce_ignoraCanceladasYLaPropia() {
        de8a10.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.saveAndFlush(de8a10);
        assertThat(cruza(8, 10, -1L)).isFalse();

        Reserva otra = reservaRepository.save(reserva(14, 16, EstadoReserva.PENDIENTE));
        assertThat(cruza(14, 16, otra.getId())).isFalse();
    }

    @Test
    void totalPagado_sumaLosPagosDeLaReserva() {
        assertThat(pagoRepository.totalPagado(de8a10.getId())).isEqualByComparingTo("0");

        pagoRepository.save(pago(new BigDecimal("50000")));
        pagoRepository.save(pago(new BigDecimal("30000")));

        assertThat(pagoRepository.totalPagado(de8a10.getId())).isEqualByComparingTo("80000");
    }

    private Pago pago(BigDecimal valor) {
        Pago p = new Pago();
        p.setReserva(de8a10);
        p.setUsuario(usuario);
        p.setValor(valor);
        p.setMetodo(MetodoPago.NEQUI);
        return p;
    }
}
