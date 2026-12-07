package dev.andres.login_with_ec2.application.service;

import dev.andres.login_with_ec2.application.port.in.LoginUseCase;
import dev.andres.login_with_ec2.application.port.out.TokenServicePort;
import dev.andres.login_with_ec2.application.port.out.UserRepositoryPort;
import dev.andres.login_with_ec2.domain.exception.InvalidCredentialsException;
import dev.andres.login_with_ec2.domain.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService implements LoginUseCase {
    private final UserRepositoryPort users;
    private final TokenServicePort tokens;
    private final PasswordEncoder passwordEncoder;

    public LoginService(UserRepositoryPort users, TokenServicePort tokens, PasswordEncoder passwordEncoder) {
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
}
