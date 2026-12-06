package co.edu.univalle.usuarios.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de error que devuelve el API. */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String mensaje,
        Map<String, String> errores
) {
    public static ErrorResponse of(int status, String mensaje) {
        return new ErrorResponse(LocalDateTime.now(), status, mensaje, Map.of());
    }
}
