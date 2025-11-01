package irenly.carhub.domain.ports.in.admin;

import irenly.carhub.domain.model.User;
import java.util.List;

public interface ListUsersUseCase {
    List<User> listAll();
}

