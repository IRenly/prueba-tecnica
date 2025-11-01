package irenly.carhub.domain.exception;

/**
 * Excepción base para errores de dominio.
 * Todas las excepciones de dominio deben extender esta clase.
 */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}

