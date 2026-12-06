package co.edu.univalle.frontend.api;

import java.util.List;

/** Error devuelto por el API (a través del gateway), listo para mostrar en pantalla. */
public class ApiException extends RuntimeException {

    private final int status;
    private final List<String> detalles;

    public ApiException(int status, String mensaje, List<String> detalles) {
        super(mensaje);
        this.status = status;
        this.detalles = detalles;
    }

    public int getStatus() { return status; }
    public List<String> getDetalles() { return detalles; }
}
