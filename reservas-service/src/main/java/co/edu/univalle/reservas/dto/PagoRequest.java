package co.edu.univalle.reservas.dto;

import co.edu.univalle.reservas.entity.MetodoPago;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PagoRequest(
        @NotNull(message = "La reserva es obligatoria") Long reservaId,
        @NotNull(message = "El usuario es obligatorio") Long usuarioId,

        @NotNull(message = "El valor es obligatorio")
        @DecimalMin(value = "0", inclusive = false, message = "El valor debe ser mayor que 0")
        @Digits(integer = 8, fraction = 2, message = "El valor admite máximo 8 enteros y 2 decimales")
        BigDecimal valor,

        @NotNull(message = "El método de pago es obligatorio") MetodoPago metodo
) {
}
