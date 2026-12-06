package co.edu.univalle.canchas.dto;

import co.edu.univalle.canchas.entity.TipoCancha;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Datos para crear o editar una cancha. Si activa viene null, se toma como true. */
public record CanchaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite máximo 100 caracteres")
        String nombre,

        @NotNull(message = "El tipo es obligatorio")
        TipoCancha tipo,

        @NotNull(message = "El precio por hora es obligatorio")
        @DecimalMin(value = "0", inclusive = false, message = "El precio por hora debe ser mayor que 0")
        @Digits(integer = 8, fraction = 2, message = "El precio admite máximo 8 enteros y 2 decimales")
        BigDecimal precioHora,

        @Size(max = 255, message = "La descripción admite máximo 255 caracteres")
        String descripcion,

        Boolean activa
) {
}
