package irenly.carhub.infrastructure.web.util;

import irenly.carhub.domain.model.Role;
import irenly.carhub.domain.ports.out.TokenProviderPort;
import irenly.carhub.domain.exception.AuthenticationException;
import irenly.carhub.infrastructure.web.constant.ApiConstants;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Utilidades para extraer información de autenticación de las requests HTTP.
 */
public final class AuthUtils {
    
    private AuthUtils() {
        // Utility class
    }
    
    /**
     * Extrae el ID del usuario del token JWT en la request.
     * 
     * @param request La request HTTP
     * @param tokenProvider El proveedor de tokens
     * @return El ID del usuario
     * @throws AuthenticationException si el token es inválido o no está presente
     */
    public static Long extractUserId(HttpServletRequest request, TokenProviderPort tokenProvider) {
        String token = extractToken(request);
        try {
            String uid = tokenProvider.getClaim(token, "uid", String.class);
            return Long.parseLong(uid);
        } catch (Exception e) {
            throw new AuthenticationException(ApiConstants.ERROR_INVALID_TOKEN);
        }
    }
    
    /**
     * Extrae el rol del usuario del token JWT en la request.
     * 
     * @param request La request HTTP
     * @param tokenProvider El proveedor de tokens
     * @return El rol del usuario
     * @throws AuthenticationException si el token es inválido o no está presente
     */
    public static Role extractUserRole(HttpServletRequest request, TokenProviderPort tokenProvider) {
        String token = extractToken(request);
        try {
            String roleStr = tokenProvider.getClaim(token, "role", String.class);
            return Role.valueOf(roleStr);
        } catch (Exception e) {
            throw new AuthenticationException(ApiConstants.ERROR_INVALID_TOKEN);
        }
    }
    
    /**
     * Verifica si el usuario autenticado es administrador.
     * 
     * @param request La request HTTP
     * @param tokenProvider El proveedor de tokens
     * @return true si es administrador, false en caso contrario
     */
    public static boolean isAdmin(HttpServletRequest request, TokenProviderPort tokenProvider) {
        try {
            Role role = extractUserRole(request, tokenProvider);
            return role == Role.ADMIN;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Extrae el token JWT del header Authorization.
     * 
     * @param request La request HTTP
     * @return El token sin el prefijo "Bearer "
     * @throws AuthenticationException si el header no está presente o es inválido
     */
    private static String extractToken(HttpServletRequest request) {
        String header = request.getHeader(ApiConstants.HEADER_AUTHORIZATION);
        if (header == null || !header.startsWith(ApiConstants.BEARER_PREFIX)) {
            throw new AuthenticationException(ApiConstants.ERROR_INVALID_TOKEN);
        }
        return header.substring(ApiConstants.BEARER_PREFIX.length());
    }
}

