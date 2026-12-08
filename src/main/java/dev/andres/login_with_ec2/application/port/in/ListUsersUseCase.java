package dev.andres.login_with_ec2.application.port.in;

import dev.andres.login_with_ec2.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface ListUsersUseCase {
    List<User> listUsers();
    Optional<User> findUserByUsername(String username);
}
