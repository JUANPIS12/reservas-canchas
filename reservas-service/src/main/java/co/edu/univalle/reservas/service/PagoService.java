package co.edu.univalle.reservas.service;

import co.edu.univalle.reservas.dto.PagoRequest;
import co.edu.univalle.reservas.dto.PagoResponse;
import co.edu.univalle.reservas.entity.EstadoReserva;
import co.edu.univalle.reservas.entity.Pago;
import co.edu.univalle.reservas.entity.Reserva;
import co.edu.univalle.reservas.entity.Usuario;
import co.edu.univalle.reservas.exception.ConflictoException;
import co.edu.univalle.reservas.exception.RecursoNoEncontradoException;
import co.edu.univalle.reservas.repository.PagoRepository;
import co.edu.univalle.reservas.repository.ReservaRepository;
import co.edu.univalle.reservas.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;

    public PagoService(PagoRepository pagoRepository,
                       ReservaRepository reservaRepository,
                       UsuarioRepository usuarioRepository) {
        this.pagoRepository = pagoRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<PagoResponse> listar(Long reservaId) {
        List<Pago> pagos = (reservaId == null)
                ? pagoRepository.findAll(Sort.by("id"))
                : pagoRepository.findByReservaIdOrderByIdAsc(reservaId);
        return pagos.stream().map(PagoResponse::from).toList();
    }

    public PagoResponse obtener(Long id) {
        return PagoResponse.from(buscar(id));
    }

    /** Registra un pago. Si con él se completa el valor total, la reserva pasa a CONFIRMADA. */
    @Transactional
    public PagoResponse crear(PagoRequest req) {
        Reserva reserva = reservaRepository.findById(req.reservaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la reserva con id " + req.reservaId()));
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ConflictoException("No se puede pagar una reserva cancelada");
        }
        Usuario usuario = usuarioRepository.findById(req.usuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + req.usuarioId()));

        BigDecimal pagado = pagoRepository.totalPagado(reserva.getId());
        BigDecimal saldo = reserva.getValorTotal().subtract(pagado);
        if (req.valor().compareTo(saldo) > 0) {
            throw new ConflictoException("El pago excede el saldo pendiente de la reserva ($" + saldo + ")");
        }

        Pago p = new Pago();
        p.setReserva(reserva);
        p.setUsuario(usuario);
        p.setValor(req.valor());
        p.setMetodo(req.metodo());
        Pago guardado = pagoRepository.save(p);

        if (req.valor().compareTo(saldo) == 0) {
            reserva.setEstado(EstadoReserva.CONFIRMADA);
        }
        return PagoResponse.from(guardado);
    }

    /** Elimina un pago. Si la reserva estaba CONFIRMADA y queda saldo, vuelve a PENDIENTE. */
    @Transactional
    public void eliminar(Long id) {
        Pago p = buscar(id);
        Reserva reserva = p.getReserva();
        pagoRepository.delete(p);
        if (reserva.getEstado() == EstadoReserva.CONFIRMADA) {
            reserva.setEstado(EstadoReserva.PENDIENTE);
        }
    }

    private Pago buscar(Long id) {
        return pagoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pago con id " + id));
    }
}
