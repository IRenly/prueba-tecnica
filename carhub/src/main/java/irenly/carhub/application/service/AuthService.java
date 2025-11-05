package irenly.carhub.application.service;

import irenly.carhub.domain.exception.AuthenticationException;
import irenly.carhub.domain.exception.BusinessValidationException;
import irenly.carhub.domain.exception.UserNotFoundException;
import irenly.carhub.domain.model.Role;
import irenly.carhub.domain.model.User;
import irenly.carhub.domain.ports.in.LoginUseCase;
import irenly.carhub.domain.ports.in.RegisterUserUseCase;
import irenly.carhub.domain.ports.out.PasswordHasherPort;
import irenly.carhub.domain.ports.out.TokenProviderPort;
import irenly.carhub.domain.ports.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio de aplicación para autenticación y registro de usuarios.
 * Implementa los casos de uso relacionados con autenticación.
 */
@Service
public class AuthService implements RegisterUserUseCase, LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;
    private final TokenProviderPort tokenProvider;

    public AuthService(UserRepositoryPort userRepository, PasswordHasherPort passwordHasher, TokenProviderPort tokenProvider) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public User register(String email, String rawPassword, String fullName) {
        userRepository.findByEmail(email).ifPresent(u -> { 
            throw new BusinessValidationException("Email already registered"); 
        });
        User user = new User(null, email, passwordHasher.hash(rawPassword), fullName, Role.USER, Instant.now());
        return userRepository.save(user);
    }   

    @Override
    public String login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new AuthenticationException("Invalid credentials"));
        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid credentials");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", user.getId().toString());
        claims.put("role", user.getRole().name());
        return tokenProvider.createToken(user.getEmail(), claims);
    }

    public String createRefreshForUser(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", user.getId().toString());
        claims.put("role", user.getRole().name());
        return tokenProvider.createRefreshToken(user.getEmail(), claims);
    }

    public String createRefreshByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UserNotFoundException(email));
        return createRefreshForUser(user);
    }

    public String refresh(String refreshToken) {
        if (!tokenProvider.isValid(refreshToken) || !tokenProvider.isRefreshToken(refreshToken)) {
            throw new AuthenticationException("Invalid refresh token");
        }
        String email = tokenProvider.getSubject(refreshToken);
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new AuthenticationException("Invalid refresh token"));
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", user.getId().toString());
        claims.put("role", user.getRole().name());
        return tokenProvider.createToken(email, claims);
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
