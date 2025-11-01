package irenly.carhub.domain.ports.in.cars;

import irenly.carhub.domain.model.Car;
import java.util.List;

public interface ListUserCarsUseCase {
    List<Car> listByUser(Long userId);
}


