package irenly.carhub.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public static class RegisterRequest {
        @Email(message = "Email must be valid")
        @NotBlank(message = "Email is required")
        public String email;
        
        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        @Pattern(regexp = "^(?=.*[0-9]).+$", message = "Password must contain at least one number")
        public String password;
        
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        public String fullName;
    }

    public static class LoginRequest {
        @Email(message = "Email must be valid")
        @NotBlank(message = "Email is required")
        public String email;
        
        @NotBlank(message = "Password is required")
        public String password;
    }

    public static class TokenResponse {
        public String token;
        public TokenResponse(String token) { this.token = token; }
    }

    public static class UpdateProfileRequest {
        @Email(message = "Email must be valid")
        @NotBlank(message = "Email is required")
        public String email;
        
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
        public String fullName;
    }

    public static class ChangePasswordRequest {
        @NotBlank(message = "Current password is required")
        public String currentPassword;
        
        @NotBlank(message = "New password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        @Pattern(regexp = "^(?=.*[0-9]).+$", message = "Password must contain at least one number")
        public String newPassword;
    }

    public static class UserProfileResponse {
        public Long id;
        public String email;
        public String fullName;
        public String role;
        public String createdAt;
    }

    public static class MessageResponse {
        public String message;
        public MessageResponse(String message) {
            this.message = message;
        }
    }

    public static class RegisterResponse {
        public Long id;
        public String email;
        public String fullName;
        public String message;
        public RegisterResponse(Long id, String email, String fullName) {
            this.id = id;
            this.email = email;
            this.fullName = fullName;
            this.message = "Usuario registrado exitosamente";
        }
    }
}


