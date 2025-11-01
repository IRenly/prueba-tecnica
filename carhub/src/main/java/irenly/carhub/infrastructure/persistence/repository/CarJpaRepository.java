package irenly.carhub.infrastructure.persistence.repository;

import irenly.carhub.infrastructure.persistence.entity.CarEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarJpaRepository extends JpaRepository<CarEntity, Long> {
    List<CarEntity> findByUserId(Long userId);
    Optional<CarEntity> findByIdAndUserId(Long carId, Long userId);
    boolean existsByUserIdAndPlateNumber(Long userId, String plateNumber);
    boolean existsByPlateNumber(String plateNumber);
    void deleteByUserId(Long userId);
}


