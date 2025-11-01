package irenly.carhub.domain.ports.in.admin;

import irenly.carhub.domain.model.Role;
import irenly.carhub.domain.model.User;

public interface UpdateUserRoleUseCase {
    User updateRole(Long userId, Role newRole);
}

