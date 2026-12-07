package dev.andres.login_with_ec2.infrastructure.adapter.out.persistence;

import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.application.port.out.UserRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryUserRepository implements UserRepositoryPort {
    private final Map<String, User> users;

    public InMemoryUserRepository(@Value("${app.auth.default-username:demo}") String username,
                                  @Value("${app.auth.default-password:ChangeMe123!}") String password,
                                  PasswordEncoder encoder) {
        this.users = Map.of(username, new User(username, encoder.encode(password)));
    }

    @Override public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }
}
