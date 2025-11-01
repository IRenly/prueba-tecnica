package irenly.carhub.domain.ports.in;

public interface ChangePasswordUseCase {
    void changePassword(Long userId, String currentPassword, String newPassword);
}

