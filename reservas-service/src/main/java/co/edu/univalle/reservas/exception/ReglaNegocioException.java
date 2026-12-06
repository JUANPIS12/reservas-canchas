package co.edu.univalle.reservas.exception;

/** HTTP 400 - los datos no cumplen una regla del negocio (ej. horario fuera de atención). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
