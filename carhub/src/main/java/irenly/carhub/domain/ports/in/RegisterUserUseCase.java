package irenly.carhub.domain.ports.in;

import irenly.carhub.domain.model.User;

public interface RegisterUserUseCase {
    User register(String email, String rawPassword, String fullName);
}


