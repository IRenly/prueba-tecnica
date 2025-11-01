package irenly.carhub.domain.ports.in.cars;

public interface DeleteCarUseCase {
    void delete(Long userId, Long carId);
}


