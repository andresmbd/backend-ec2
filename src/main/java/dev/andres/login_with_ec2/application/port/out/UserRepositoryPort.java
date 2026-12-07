package dev.andres.login_with_ec2.application.port.out;

import dev.andres.login_with_ec2.domain.model.User;
import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByUsername(String username);
    User save(User user);
}
