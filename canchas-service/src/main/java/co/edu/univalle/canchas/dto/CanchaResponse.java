package co.edu.univalle.canchas.dto;

import co.edu.univalle.canchas.entity.Cancha;
import co.edu.univalle.canchas.entity.TipoCancha;

import java.math.BigDecimal;

public record CanchaResponse(
        Long id,
        String nombre,
        TipoCancha tipo,
        BigDecimal precioHora,
        String descripcion,
        boolean activa
) {
    public static CanchaResponse from(Cancha c) {
        return new CanchaResponse(c.getId(), c.getNombre(), c.getTipo(),
                c.getPrecioHora(), c.getDescripcion(), c.isActiva());
    }
}
