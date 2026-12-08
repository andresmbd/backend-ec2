package dev.andres.login_with_ec2.application.port.out;

import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.domain.enums.Role;
import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByUsername(String username);
    List<User> findAll();
    User save(User user);
    void updateRole(String username, Role role);
}
