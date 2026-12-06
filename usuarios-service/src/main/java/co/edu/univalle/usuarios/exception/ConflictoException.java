package co.edu.univalle.usuarios.exception;

/** HTTP 409 - el dato choca con otro existente (ej. email repetido). */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
