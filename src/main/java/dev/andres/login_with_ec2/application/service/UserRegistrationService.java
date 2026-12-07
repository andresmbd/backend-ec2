package dev.andres.login_with_ec2.application.service;

import dev.andres.login_with_ec2.application.port.in.RegisterUserUseCase;
import dev.andres.login_with_ec2.application.port.out.UserRepositoryPort;
import dev.andres.login_with_ec2.domain.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserRegistrationService implements RegisterUserUseCase {
    private final UserRepositoryPort users;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(UserRepositoryPort users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(User user) {
        if (users.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }
        return users.save(new User(user.getUsername(), passwordEncoder.encode(user.getPassword())));
    }
}
