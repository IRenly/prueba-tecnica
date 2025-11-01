package irenly.carhub.domain.exception;

/**
 * Excepción lanzada cuando hay un error de autenticación o autorización.
 */
public class AuthenticationException extends DomainException {
    public AuthenticationException(String message) {
        super(message);
    }
}

