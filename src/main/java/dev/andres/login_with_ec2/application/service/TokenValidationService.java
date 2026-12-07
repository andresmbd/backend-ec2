package dev.andres.login_with_ec2.application.service;

import dev.andres.login_with_ec2.application.port.in.ValidateTokenUseCase;
import dev.andres.login_with_ec2.application.port.out.TokenServicePort;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class TokenValidationService implements ValidateTokenUseCase {
    private final TokenServicePort tokens;

    public TokenValidationService(TokenServicePort tokens) {
        this.tokens = tokens;
    }

    @Override
    public Optional<String> validate(String token) {
        return tokens.subject(token);
    }
}
