package irenly.carhub.domain.ports.in;

import irenly.carhub.domain.model.User;

public interface UpdateProfileUseCase {
    User updateProfile(Long userId, String email, String fullName);
}

