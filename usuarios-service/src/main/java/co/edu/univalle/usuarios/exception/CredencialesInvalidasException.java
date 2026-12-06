package co.edu.univalle.usuarios.exception;

/** HTTP 401 - email o contraseña incorrectos. */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
