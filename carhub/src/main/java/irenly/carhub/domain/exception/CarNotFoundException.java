package irenly.carhub.domain.exception;

/**
 * Excepción lanzada cuando un auto no es encontrado.
 */
public class CarNotFoundException extends DomainException {
    public CarNotFoundException(Long carId) {
        super("Car not found with id: " + carId);
    }

    public CarNotFoundException(Long userId, Long carId) {
        super("Car not found with id: " + carId + " for user: " + userId);
    }
}

