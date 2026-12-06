package co.edu.univalle.reservas.exception;

/** HTTP 503 - otro microservicio no responde. */
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
