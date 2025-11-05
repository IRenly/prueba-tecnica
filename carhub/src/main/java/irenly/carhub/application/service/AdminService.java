package irenly.carhub.application.service;

import irenly.carhub.domain.exception.BusinessValidationException;
import irenly.carhub.domain.exception.UserNotFoundException;
import irenly.carhub.domain.model.Role;
import irenly.carhub.domain.model.User;
import irenly.carhub.domain.ports.in.admin.DeleteUserUseCase;
import irenly.carhub.domain.ports.in.admin.ListUsersUseCase;
import irenly.carhub.domain.ports.in.admin.UpdateUserRoleUseCase;
import irenly.carhub.domain.ports.in.admin.UpdateUserUseCase;
import irenly.carhub.domain.ports.out.CarRepositoryPort;
import irenly.carhub.domain.ports.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de aplicación para la administración de usuarios.
 * Requiere privilegios de administrador para todas las operaciones.
 */
@Service
public class AdminService implements ListUsersUseCase, UpdateUserRoleUseCase, UpdateUserUseCase, DeleteUserUseCase {

    private final UserRepositoryPort userRepository;
    private final CarRepositoryPort carRepository;

    public AdminService(UserRepositoryPort userRepository, CarRepositoryPort carRepository) {
        this.userRepository = userRepository;
        this.carRepository = carRepository;
    }

    @Override
    public List<User> listAll() {
        return userRepository.findAll();
    }

    @Override
    public User updateRole(Long userId, Role newRole) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId));
        
        User updated = new User(
            user.getId(),
            user.getEmail(),
            user.getPasswordHash(),
            user.getFullName(),
            newRole,
            user.getCreatedAt()
        );
        
        return userRepository.save(updated);
    }

    @Override
    public User updateUser(Long userId, String email, String fullName, Role role) {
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
            role,
            user.getCreatedAt()
        );

        return userRepository.save(updated);
    }

    @Override
    @Transactional
    public void delete(Long userId) {
        if (!userRepository.findById(userId).isPresent()) {
            throw new UserNotFoundException(userId);
        }
        
        // Eliminar todos los carros del usuario antes de eliminar el usuario
        carRepository.deleteByUserId(userId);
        
        // Ahora eliminar el usuario
        userRepository.deleteById(userId);
    }

    @Transactional
    public int deleteAndGetCarsCount(Long userId) {
        if (!userRepository.findById(userId).isPresent()) {
            throw new UserNotFoundException(userId);
        }
        
        // Contar los carros antes de eliminarlos
        int carsCount = carRepository.findByUserId(userId).size();
        
        // Eliminar todos los carros del usuario antes de eliminar el usuario
        carRepository.deleteByUserId(userId);
        
        // Ahora eliminar el usuario
        userRepository.deleteById(userId);
        
        return carsCount;
    }
}

