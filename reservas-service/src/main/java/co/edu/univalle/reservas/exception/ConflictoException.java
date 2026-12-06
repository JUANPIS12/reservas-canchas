package co.edu.univalle.reservas.exception;

/** HTTP 409 - choca con datos existentes (ej. horario ocupado). */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
