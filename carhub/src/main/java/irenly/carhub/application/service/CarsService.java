package irenly.carhub.application.service;

import irenly.carhub.domain.exception.BusinessValidationException;
import irenly.carhub.domain.exception.CarNotFoundException;
import irenly.carhub.domain.model.Car;
import irenly.carhub.domain.ports.in.cars.CreateCarUseCase;
import irenly.carhub.domain.ports.in.cars.DeleteCarUseCase;
import irenly.carhub.domain.ports.in.cars.ListUserCarsUseCase;
import irenly.carhub.domain.ports.in.cars.UpdateCarUseCase;
import irenly.carhub.domain.ports.out.CarRepositoryPort;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de aplicación para la gestión de autos.
 * Implementa los casos de uso relacionados con vehículos.
 */
@Service
public class CarsService implements CreateCarUseCase, ListUserCarsUseCase, UpdateCarUseCase, DeleteCarUseCase {
    private final CarRepositoryPort cars;

    public CarsService(CarRepositoryPort cars) {
        this.cars = cars;
    }

    @Override
    public Car create(Long userId, String brand, String model, int year, String licensePlate, String color) {
        if (cars.existsByLicensePlate(licensePlate)) {
            throw new BusinessValidationException("License plate already exists");
        }
        Car car = new Car(null, userId, brand, model, year, licensePlate, color, Instant.now());
        return cars.save(car);
    }

    @Override
    public List<Car> listByUser(Long userId) {
        return cars.findByUserId(userId);
    }

    public List<Car> listAll() {
        return cars.findAll();
    }

    public Optional<Car> findByIdAndUserId(Long userId, Long carId) {
        return cars.findByIdAndUserId(carId, userId); // El port espera (carId, userId)
    }

    public Optional<Car> findById(Long carId) {
        return cars.findById(carId);
    }

    @Override
    public Car update(Long userId, Long carId, String brand, String model, int year, String licensePlate, String color) {
        Car current = cars.findByIdAndUserId(carId, userId)
            .orElseThrow(() -> new CarNotFoundException(userId, carId));
        
        // Verificar si la placa ya existe en otro auto (excluyendo el actual)
        if (!current.getLicensePlate().equals(licensePlate) && cars.existsByLicensePlate(licensePlate)) {
            throw new BusinessValidationException("License plate already exists");
        }
        
        Car updated = new Car(current.getId(), userId, brand, model, year, licensePlate, color, current.getCreatedAt());
        return cars.save(updated);
    }

    public Car updateAdmin(Long carId, String brand, String model, int year, String licensePlate, String color) {
        Car current = cars.findById(carId)
            .orElseThrow(() -> new CarNotFoundException(carId));
        
        // Verificar si la placa ya existe en otro auto (excluyendo el actual)
        if (!current.getLicensePlate().equals(licensePlate) && cars.existsByLicensePlate(licensePlate)) {
            throw new BusinessValidationException("License plate already exists");
        }
        
        Car updated = new Car(current.getId(), current.getUserId(), brand, model, year, licensePlate, color, current.getCreatedAt());
        return cars.save(updated);
    }

    @Override
    public void delete(Long userId, Long carId) {
        cars.findByIdAndUserId(carId, userId)
            .orElseThrow(() -> new CarNotFoundException(userId, carId));
        cars.deleteById(carId);
    }

    public void deleteById(Long carId) {
        cars.findById(carId)
            .orElseThrow(() -> new CarNotFoundException(carId));
        cars.deleteById(carId);
    }
}


