package irenly.carhub.infrastructure.persistence.mapper;

import irenly.carhub.domain.model.Car;
import irenly.carhub.domain.model.User;
import irenly.carhub.infrastructure.persistence.entity.CarEntity;
import irenly.carhub.infrastructure.persistence.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DomainEntityMapper {

    // User
    @Mapping(target = "passwordHash", source = "passwordHash")
    @Mapping(target = "id", ignore = true)
    UserEntity toEntity(User user);
    User toDomain(UserEntity entity);

    // Car
    @Mapping(target = "plateNumber", source = "licensePlate")
    CarEntity toEntity(Car car);
    @Mapping(target = "licensePlate", source = "plateNumber")
    Car toDomain(CarEntity entity);
}


