package irenly.carhub.application.service;

import irenly.carhub.domain.exception.AuthenticationException;
import irenly.carhub.domain.exception.BusinessValidationException;
import irenly.carhub.domain.exception.UserNotFoundException;
import irenly.carhub.domain.model.User;
import irenly.carhub.domain.ports.in.ChangePasswordUseCase;
import irenly.carhub.domain.ports.in.UpdateProfileUseCase;
import irenly.carhub.domain.ports.out.PasswordHasherPort;
import irenly.carhub.domain.ports.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
/**
 * Servicio de aplicación para la gestión del perfil de usuario.
 * Permite actualizar datos personales y cambiar contraseña.
 */
@Service
public class ProfileService implements UpdateProfileUseCase, ChangePasswordUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;

    public ProfileService(UserRepositoryPort userRepository, PasswordHasherPort passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public User updateProfile(Long userId, String email, String fullName) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));

        // Verificar si el email ya está en uso por otro usuario
        if (!user.getEmail().equals(email)) {
            userRepository.findByEmail(email).ifPresent(u -> {
                throw new BusinessValidationException("Email already registered");
            });
        }

        User updated = new User(
            user.getId(),
            email,
            user.getPasswordHash(),
            fullName,
            user.getRole(),
            user.getCreatedAt()
        );

        return userRepository.save(updated);
    }

    @Override
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));

        if (!passwordHasher.matches(currentPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Current password is incorrect");
        }

        User updated = new User(
            user.getId(),
            user.getEmail(),
            passwordHasher.hash(newPassword),
            user.getFullName(),
            user.getRole(),
            user.getCreatedAt()
        );

        userRepository.save(updated);
    }
}

