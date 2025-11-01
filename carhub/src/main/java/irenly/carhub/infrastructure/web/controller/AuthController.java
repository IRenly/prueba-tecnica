package irenly.carhub.infrastructure.web.controller;

import irenly.carhub.application.service.AuthService;
import irenly.carhub.application.service.ProfileService;
import irenly.carhub.domain.model.User;
import irenly.carhub.domain.ports.out.TokenProviderPort;
import irenly.carhub.infrastructure.web.dto.AuthDtos;
import irenly.carhub.infrastructure.web.mapper.WebDtoMapper;
import irenly.carhub.infrastructure.web.util.AuthUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Controlador REST para autenticación y gestión de perfil de usuario.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final ProfileService profileService;
    private final TokenProviderPort tokenProvider;
    private final WebDtoMapper mapper;

    public AuthController(AuthService authService, ProfileService profileService, TokenProviderPort tokenProvider, WebDtoMapper mapper) {
        this.authService = authService;
        this.profileService = profileService;
        this.tokenProvider = tokenProvider;
        this.mapper = mapper;
    }

    /**
     * Registra un nuevo usuario en el sistema.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthDtos.RegisterResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest body) {
        logger.debug("POST /auth/register - email={}", body.email);
        
        User user = authService.register(body.email, body.password, body.fullName);
        logger.info("User registered: id={}, email={}", user.getId(), user.getEmail());
        
        AuthDtos.RegisterResponse response = new AuthDtos.RegisterResponse(
            user.getId(),
            user.getEmail(),
            user.getFullName()
        );
        return ResponseEntity.status(201).body(response);
    }

    /**
     * Inicia sesión y obtiene un token JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthDtos.TokenResponse> login(@Valid @RequestBody AuthDtos.LoginRequest body) {
        logger.debug("POST /auth/login - email={}", body.email);
        long t0 = System.currentTimeMillis();
        
        String access = authService.login(body.email, body.password);
        String refresh = authService.createRefreshByEmail(body.email);
        ResponseCookie cookie = ResponseCookie.from("refreshToken", refresh)
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .build();
        
        long took = System.currentTimeMillis() - t0;
        logger.info("User logged in: email={}, took {}ms", body.email, took);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthDtos.TokenResponse(access));
    }

    /**
     * Renueva el token de acceso usando el refresh token almacenado en cookies.
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthDtos.TokenResponse> refresh(HttpServletRequest request) {
        logger.debug("POST /auth/refresh");
        
        String refresh = null;
        if (request.getCookies() != null) {
            for (var c : request.getCookies()) {
                if ("refreshToken".equals(c.getName())) { 
                    refresh = c.getValue(); 
                    break; 
                }
            }
        }
        if (refresh == null) { 
            logger.warn("Refresh token missing in cookies");
            throw new IllegalArgumentException("missing refresh token"); 
        }
        
        String access = authService.refresh(refresh);
        logger.debug("Token refreshed successfully");
        return ResponseEntity.ok(new AuthDtos.TokenResponse(access));
    }

    /**
     * Cierra la sesión del usuario eliminando el refresh token.
     */
    @PostMapping("/logout")
    public ResponseEntity<AuthDtos.MessageResponse> logout() {
        logger.debug("POST /auth/logout");
        
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        
        logger.info("User logged out");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new AuthDtos.MessageResponse("Sesión cerrada exitosamente"));
    }

    /**
     * Obtiene el perfil del usuario autenticado.
     */
    @GetMapping("/me")
    public ResponseEntity<AuthDtos.UserProfileResponse> getCurrentUser(HttpServletRequest request) {
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        logger.debug("GET /auth/me - userId={}", userId);
        
        User user = authService.getUserById(userId);
        return ResponseEntity.ok(mapper.toUserProfileResponse(user));
    }

    /**
     * Actualiza el perfil del usuario autenticado (email y nombre completo).
     */
    @PutMapping("/profile")
    public ResponseEntity<AuthDtos.UserProfileResponse> updateProfile(
            @Valid @RequestBody AuthDtos.UpdateProfileRequest body,
            HttpServletRequest request) {
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        logger.debug("PUT /auth/profile - userId={}", userId);
        
        User updated = profileService.updateProfile(userId, body.email, body.fullName);
        logger.info("Profile updated: userId={}, email={}", userId, body.email);
        
        return ResponseEntity.ok(mapper.toUserProfileResponse(updated));
    }

    /**
     * Cambia la contraseña del usuario autenticado.
     */
    @PutMapping("/password")
    public ResponseEntity<AuthDtos.MessageResponse> changePassword(
            @Valid @RequestBody AuthDtos.ChangePasswordRequest body,
            HttpServletRequest request) {
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        logger.debug("PUT /auth/password - userId={}", userId);
        
        profileService.changePassword(userId, body.currentPassword, body.newPassword);
        logger.info("Password changed: userId={}", userId);
        
        return ResponseEntity.ok(new AuthDtos.MessageResponse("Contraseña actualizada exitosamente"));
    }
}


