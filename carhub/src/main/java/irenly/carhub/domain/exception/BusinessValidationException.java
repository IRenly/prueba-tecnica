package irenly.carhub.domain.exception;

/**
 * Excepción lanzada cuando hay un error de validación de negocio.
 */
public class BusinessValidationException extends DomainException {
    public BusinessValidationException(String message) {
        super(message);
    }
}

