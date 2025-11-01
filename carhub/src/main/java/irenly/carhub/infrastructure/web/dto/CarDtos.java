package irenly.carhub.infrastructure.web.dto;

import jakarta.validation.constraints.*;

public class CarDtos {
    public static class CarResponse {
        public Long id;
        public String brand;
        public String model;
        public int year;
        public String licensePlate; // back expone licensePlate
        public String color;
        public Long userId; // ID del usuario propietario
        public String createdAt; // Fecha de creación
    }

    public static class CreateCarRequest {
        @NotBlank public String brand;
        @NotBlank public String model;
        @Min(1900) @Max(2100) public int year;
        @NotBlank public String licensePlate;
        @NotBlank public String color;
    }

    public static class UpdateCarRequest extends CreateCarRequest { }

    public static class MessageResponse {
        public String message;
        public MessageResponse(String message) {
            this.message = message;
        }
    }

    public static class DeleteCarResponse {
        public String message;
        public Long deletedId;
        public DeleteCarResponse(Long deletedId) {
            this.deletedId = deletedId;
            this.message = "Auto eliminado exitosamente";
        }
    }
}
