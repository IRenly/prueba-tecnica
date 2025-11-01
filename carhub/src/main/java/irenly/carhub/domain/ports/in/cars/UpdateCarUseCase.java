package irenly.carhub.domain.ports.in.cars;

import irenly.carhub.domain.model.Car;

public interface UpdateCarUseCase {
    Car update(Long userId, Long carId, String brand, String model, int year, String licensePlate, String color);
}


