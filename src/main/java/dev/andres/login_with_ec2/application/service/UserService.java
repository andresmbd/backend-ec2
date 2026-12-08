package dev.andres.login_with_ec2.application.service;

import dev.andres.login_with_ec2.application.port.in.ListUsersUseCase;
import dev.andres.login_with_ec2.application.port.in.LoginUseCase;
import dev.andres.login_with_ec2.application.port.in.RegisterUserUseCase;
import dev.andres.login_with_ec2.application.port.out.TokenServicePort;
import dev.andres.login_with_ec2.application.port.out.UserRepositoryPort;
import dev.andres.login_with_ec2.domain.enums.Role;
import dev.andres.login_with_ec2.domain.exception.InvalidCredentialsException;
import dev.andres.login_with_ec2.domain.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements LoginUseCase, RegisterUserUseCase, ListUsersUseCase {
    private final UserRepositoryPort users;
    private final TokenServicePort tokens;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepositoryPort users, TokenServicePort tokens, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String login(String username, String password) {
        User user = users.findByUsername(username)
                .filter(candidate -> passwordEncoder.matches(password, candidate.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException("Usuario o contraseña incorrectos"));
        return tokens.issue(user.getUsername());
    }

    @Override
    public User register(User user) {
        if (users.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }
        return users.save(new User(user.getUsername(), passwordEncoder.encode(user.getPassword()), Role.CUSTOMER));
    }

    @Override
    public List<User> listUsers() {
        return users.findAll();
    }

    @Override
    public Optional<User> findUserByUsername(String username) {
        return users.findByUsername(username);
    }
}
