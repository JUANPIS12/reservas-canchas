package co.edu.univalle.reservas.dto;

import co.edu.univalle.reservas.entity.EstadoReserva;
import co.edu.univalle.reservas.entity.Reserva;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReservaResponse(
        Long id,
        Long usuarioId,
        String usuarioNombre,
        Long canchaId,
        String canchaNombre,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        BigDecimal valorTotal,
        EstadoReserva estado,
        LocalDateTime creadoEn
) {
    public static ReservaResponse from(Reserva r) {
        return new ReservaResponse(r.getId(),
                r.getUsuario().getId(), r.getUsuario().getNombre(),
                r.getCancha().getId(), r.getCancha().getNombre(),
                r.getFecha(), r.getHoraInicio(), r.getHoraFin(),
                r.getValorTotal(), r.getEstado(), r.getCreadoEn());
    }
}
