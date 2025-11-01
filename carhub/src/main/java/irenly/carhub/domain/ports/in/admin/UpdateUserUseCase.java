package irenly.carhub.domain.ports.in.admin;

import irenly.carhub.domain.model.User;

public interface UpdateUserUseCase {
    User updateUser(Long userId, String email, String fullName, irenly.carhub.domain.model.Role role);
}

