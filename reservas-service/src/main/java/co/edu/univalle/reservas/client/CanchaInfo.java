package co.edu.univalle.reservas.client;

import java.math.BigDecimal;

/** Respuesta de GET /canchas/{id} de canchas-service (mismos campos que su CanchaResponse). */
public record CanchaInfo(
        Long id,
        String nombre,
        String tipo,
        BigDecimal precioHora,
        String descripcion,
        boolean activa
) {
}
