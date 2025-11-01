package irenly.carhub.infrastructure.persistence.adapter;

import irenly.carhub.domain.model.User;
import irenly.carhub.domain.ports.out.UserRepositoryPort;
import irenly.carhub.infrastructure.persistence.entity.UserEntity;
import irenly.carhub.infrastructure.persistence.mapper.DomainEntityMapper;
import irenly.carhub.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class UserRepositoryAdapter implements UserRepositoryPort {
    private final UserJpaRepository jpa;
    private final DomainEntityMapper mapper;

    public UserRepositoryAdapter(UserJpaRepository jpa, DomainEntityMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public User save(User user) {
        UserEntity entity;
        if (user.getId() != null) {
            // Actualizar usuario existente
            entity = jpa.findById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("user not found"));
            entity.setEmail(user.getEmail());
            entity.setPasswordHash(user.getPasswordHash());
            entity.setFullName(user.getFullName());
            entity.setRole(user.getRole());
            // No actualizar createdAt ni id
        } else {
            // Crear nuevo usuario
            entity = mapper.toEntity(user);
        }
        UserEntity saved = jpa.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpa.findAll().stream()
            .map(mapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }
}


