package irenly.carhub.domain.ports.in.cars;

import irenly.carhub.domain.model.Car;

public interface CreateCarUseCase {
    Car create(Long userId, String brand, String model, int year, String licensePlate, String color);
}


