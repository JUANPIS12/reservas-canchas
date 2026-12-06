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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CanchaRepository canchaRepository;
    private final PagoRepository pagoRepository;
    private final CanchaClient canchaClient;
    private final LocalTime apertura;
    private final LocalTime cierre;

    public ReservaService(ReservaRepository reservaRepository,
                          UsuarioRepository usuarioRepository,
                          CanchaRepository canchaRepository,
                          PagoRepository pagoRepository,
                          CanchaClient canchaClient,
                          @Value("${reservas.hora-apertura}") String apertura,
                          @Value("${reservas.hora-cierre}") String cierre) {
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.canchaRepository = canchaRepository;
        this.pagoRepository = pagoRepository;
        this.canchaClient = canchaClient;
        this.apertura = LocalTime.parse(apertura);
        this.cierre = LocalTime.parse(cierre);
    }

    /** Filtros opcionales: canchaId y/o fecha, o usuarioId. Sin filtros devuelve todas. */
    public List<ReservaResponse> listar(Long canchaId, LocalDate fecha, Long usuarioId) {
        List<Reserva> reservas;
        if (canchaId != null && fecha != null) {
            reservas = reservaRepository.findByCanchaIdAndFechaOrderByHoraInicioAsc(canchaId, fecha);
        } else if (canchaId != null) {
            reservas = reservaRepository.findByCanchaIdOrderByFechaAscHoraInicioAsc(canchaId);
        } else if (fecha != null) {
            reservas = reservaRepository.findByFechaOrderByHoraInicioAsc(fecha);
        } else if (usuarioId != null) {
            reservas = reservaRepository.findByUsuarioIdOrderByFechaAscHoraInicioAsc(usuarioId);
        } else {
            reservas = reservaRepository.findAll(Sort.by("fecha", "horaInicio"));
        }
        return reservas.stream().map(ReservaResponse::from).toList();
    }

    public ReservaResponse obtener(Long id) {
        return ReservaResponse.from(buscar(id));
    }

    @Transactional
    public ReservaResponse crear(ReservaRequest req) {
        validarHorario(req.horaInicio(), req.horaFin());
        if (req.fecha().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("No se puede reservar en una fecha pasada");
        }
        EstadoReserva estado = req.estado() == null ? EstadoReserva.PENDIENTE : req.estado();

        Reserva r = new Reserva();
        r.setEstado(estado);
        aplicar(r, req, -1L);
        return ReservaResponse.from(reservaRepository.save(r));
    }

    @Transactional
    public ReservaResponse actualizar(Long id, ReservaRequest req) {
        Reserva r = buscar(id);
        validarHorario(req.horaInicio(), req.horaFin());
        if (req.estado() != null) {
            r.setEstado(req.estado());
        }
        aplicar(r, req, id);
        return ReservaResponse.from(reservaRepository.save(r));
    }

    @Transactional
    public void eliminar(Long id) {
        Reserva r = buscar(id);
        pagoRepository.eliminarPorReserva(id);
        reservaRepository.delete(r);
    }

    /** Valida usuario, cancha (vía canchas-service), cruce de horario y calcula el valor. */
    private void aplicar(Reserva r, ReservaRequest req, Long excluirId) {
        Usuario usuario = usuarioRepository.findById(req.usuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + req.usuarioId()));

        // Comunicación entre microservicios: precio y disponibilidad vienen de canchas-service
        CanchaInfo info = canchaClient.obtener(req.canchaId());
        boolean cancelada = r.getEstado() == EstadoReserva.CANCELADA;

        if (!cancelada) {
            if (!info.activa()) {
                throw new ConflictoException("La cancha " + info.nombre() + " no está disponible para reservas");
            }
            if (reservaRepository.existeCruce(req.canchaId(), req.fecha(),
                    req.horaInicio(), req.horaFin(), excluirId)) {
                throw new ConflictoException("La cancha " + info.nombre() + " ya está reservada el "
                        + req.fecha() + " en un horario que se cruza con " + req.horaInicio() + " - " + req.horaFin());
            }
        }

        Cancha cancha = canchaRepository.findById(req.canchaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la cancha con id " + req.canchaId()));

        long horas = Duration.between(req.horaInicio(), req.horaFin()).toHours();
        r.setUsuario(usuario);
        r.setCancha(cancha);
        r.setFecha(req.fecha());
        r.setHoraInicio(req.horaInicio());
        r.setHoraFin(req.horaFin());
        r.setValorTotal(info.precioHora().multiply(BigDecimal.valueOf(horas)));
    }

    private void validarHorario(LocalTime inicio, LocalTime fin) {
        if (inicio.getMinute() != 0 || fin.getMinute() != 0 || inicio.getSecond() != 0 || fin.getSecond() != 0) {
            throw new ReglaNegocioException("Las reservas son por horas completas (ejemplo: 08:00 a 10:00)");
        }
        if (!fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La hora de fin debe ser posterior a la hora de inicio");
        }
        if (inicio.isBefore(apertura) || fin.isAfter(cierre)) {
            throw new ReglaNegocioException("El horario de atención es de " + apertura + " a " + cierre);
        }
    }

    private Reserva buscar(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la reserva con id " + id));
    }
}
