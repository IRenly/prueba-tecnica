package irenly.carhub.infrastructure.web.dto;

import irenly.carhub.domain.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AdminDtos {
    public static class UserResponse {
        public Long id;
        public String email;
        public String fullName;
        public Role role;
        public String createdAt;
    }

    public static class UpdateRoleRequest {
        @NotNull(message = "Role is required")
        public Role role;
    }

    public static class UpdateUserRequest {
        @Email(message = "Email must be valid")
        @NotBlank(message = "Email is required")
        public String email;
        
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        public String fullName;
        
        @NotNull(message = "Role is required")
        public Role role;
    }

    public static class MessageResponse {
        public String message;
        public MessageResponse(String message) {
            this.message = message;
        }
    }

    public static class DeleteUserResponse {
        public String message;
        public Long deletedId;
        public Integer deletedCarsCount;
        public DeleteUserResponse(Long deletedId, Integer deletedCarsCount) {
            this.deletedId = deletedId;
            this.deletedCarsCount = deletedCarsCount;
            this.message = deletedCarsCount > 0 
                ? String.format("Usuario y %d auto(s) eliminados exitosamente", deletedCarsCount)
                : "Usuario eliminado exitosamente";
        }
    }
}

