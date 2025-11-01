package irenly.carhub.infrastructure.persistence.adapter;

import irenly.carhub.domain.model.Car;
import irenly.carhub.domain.ports.out.CarRepositoryPort;
import irenly.carhub.infrastructure.persistence.mapper.DomainEntityMapper;
import irenly.carhub.infrastructure.persistence.repository.CarJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CarRepositoryAdapter implements CarRepositoryPort {
    private final CarJpaRepository jpa;
    private final DomainEntityMapper mapper;

    public CarRepositoryAdapter(CarJpaRepository jpa, DomainEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Car save(Car car) {
        return mapper.toDomain(jpa.save(mapper.toEntity(car)));
    }

    @Override
    public List<Car> findByUserId(Long userId) {
        return jpa.findByUserId(userId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Car> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Car> findByIdAndUserId(Long carId, Long userId) {
        return jpa.findByIdAndUserId(carId, userId).map(mapper::toDomain);
    }

    @Override
    public Optional<Car> findById(Long carId) {
        return jpa.findById(carId).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long carId) {
        jpa.deleteById(carId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        jpa.deleteByUserId(userId);
    }

    @Override
    public boolean existsByUserIdAndLicensePlate(Long userId, String licensePlate) {
        return jpa.existsByUserIdAndPlateNumber(userId, licensePlate);
    }

    @Override
    public boolean existsByLicensePlate(String licensePlate) {
        return jpa.existsByPlateNumber(licensePlate);
    }
}


