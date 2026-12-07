package dev.andres.login_with_ec2.application.port.in;

import java.util.Optional;

public interface ValidateTokenUseCase {
    Optional<String> validate(String token);
}
