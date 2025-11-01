package irenly.carhub.infrastructure.web.mapper;

import irenly.carhub.domain.model.Car;
import irenly.carhub.domain.model.User;
import irenly.carhub.infrastructure.web.dto.AdminDtos;
import irenly.carhub.infrastructure.web.dto.AuthDtos;
import irenly.carhub.infrastructure.web.dto.CarDtos;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

@Mapper(componentModel = "spring")
public interface WebDtoMapper {
    @Mapping(target = "createdAt", expression = "java(formatInstant(car.getCreatedAt()))")
    CarDtos.CarResponse toResponse(Car car);
    
    @Mapping(target = "createdAt", expression = "java(formatInstant(user.getCreatedAt()))")
    AdminDtos.UserResponse toUserResponse(User user);
    
    @Mapping(target = "createdAt", expression = "java(formatInstant(user.getCreatedAt()))")
    @Mapping(target = "role", expression = "java(user.getRole().name())")
    AuthDtos.UserProfileResponse toUserProfileResponse(User user);
    
    default String formatInstant(Instant instant) {
        if (instant == null) return null;
        return DateTimeFormatter.ISO_INSTANT.format(instant);
    }
}


