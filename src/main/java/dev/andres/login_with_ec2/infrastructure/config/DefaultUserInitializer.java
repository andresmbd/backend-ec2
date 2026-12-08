package dev.andres.login_with_ec2.infrastructure.config;

import dev.andres.login_with_ec2.application.port.out.UserRepositoryPort;
import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.domain.enums.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultUserInitializer implements CommandLineRunner {
    private final UserRepositoryPort users;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public DefaultUserInitializer(UserRepositoryPort users, PasswordEncoder passwordEncoder,
                                  @Value("${app.auth.default-username:demo}") String username,
                                  @Value("${app.auth.default-password:ChangeMe123!}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.findByUsername(username).isEmpty()) {
            users.save(new User(username, passwordEncoder.encode(password), Role.ADMIN));
        } else {
            users.updateRole(username, Role.ADMIN);
        }
    }
}
