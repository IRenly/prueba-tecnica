package irenly.carhub.infrastructure.web.constant;

/**
 * Constantes para mensajes de error y respuestas de la API.
 */
public final class ApiConstants {
    
    private ApiConstants() {
        // Utility class
    }
    
    // Mensajes de error comunes
    public static final String ERROR_INVALID_TOKEN = "Invalid or missing authentication token";
    public static final String ERROR_USER_NOT_FOUND = "User not found";
    public static final String ERROR_CAR_NOT_FOUND = "Car not found";
    public static final String ERROR_EMAIL_ALREADY_EXISTS = "Email already registered";
    public static final String ERROR_LICENSE_PLATE_ALREADY_EXISTS = "License plate already exists";
    public static final String ERROR_INVALID_CREDENTIALS = "Invalid credentials";
    public static final String ERROR_ADMIN_ACCESS_REQUIRED = "Admin access required";
    public static final String ERROR_VALIDATION_FAILED = "Validation failed";
    
    // Mensajes de éxito
    public static final String SUCCESS_USER_REGISTERED = "Usuario registrado exitosamente";
    public static final String SUCCESS_LOGOUT = "Sesión cerrada exitosamente";
    public static final String SUCCESS_PASSWORD_CHANGED = "Contraseña actualizada exitosamente";
    public static final String SUCCESS_CAR_DELETED = "Auto eliminado exitosamente";
    public static final String SUCCESS_USER_DELETED = "Usuario eliminado exitosamente";
    
    // Headers
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    
    // Roles
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";
}

