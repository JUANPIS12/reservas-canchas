package co.edu.univalle.canchas.exception;

/** HTTP 409 - el dato choca con otro existente (ej. nombre repetido). */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
