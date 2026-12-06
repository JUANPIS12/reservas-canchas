package co.edu.univalle.reservas.dto;

import co.edu.univalle.reservas.entity.EstadoReserva;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/** Datos para crear o editar una reserva. Si estado viene null: PENDIENTE al crear, se conserva al editar. */
public record ReservaRequest(
        @NotNull(message = "El usuario es obligatorio") Long usuarioId,
        @NotNull(message = "La cancha es obligatoria") Long canchaId,
        @NotNull(message = "La fecha es obligatoria") LocalDate fecha,
        @NotNull(message = "La hora de inicio es obligatoria") LocalTime horaInicio,
        @NotNull(message = "La hora de fin es obligatoria") LocalTime horaFin,
        EstadoReserva estado
) {
}
