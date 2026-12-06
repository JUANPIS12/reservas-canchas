package co.edu.univalle.reservas.dto;

import co.edu.univalle.reservas.entity.MetodoPago;
import co.edu.univalle.reservas.entity.Pago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(
        Long id,
        Long reservaId,
        Long usuarioId,
        String usuarioNombre,
        BigDecimal valor,
        MetodoPago metodo,
        LocalDateTime fechaPago
) {
    public static PagoResponse from(Pago p) {
        return new PagoResponse(p.getId(), p.getReserva().getId(),
                p.getUsuario().getId(), p.getUsuario().getNombre(),
                p.getValor(), p.getMetodo(), p.getFechaPago());
    }
}
