package irenly.carhub.domain.ports.out;

import irenly.carhub.domain.model.Car;
import java.util.List;
import java.util.Optional;

public interface CarRepositoryPort {
    Car save(Car car);
    List<Car> findByUserId(Long userId);
    List<Car> findAll();
    Optional<Car> findByIdAndUserId(Long carId, Long userId);
    Optional<Car> findById(Long carId);
    void deleteById(Long carId);
    void deleteByUserId(Long userId);
    boolean existsByUserIdAndLicensePlate(Long userId, String licensePlate);
    boolean existsByLicensePlate(String licensePlate);
}


