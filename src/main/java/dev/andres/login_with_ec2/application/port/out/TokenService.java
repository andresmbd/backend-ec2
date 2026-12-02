package dev.andres.login_with_ec2.application.port.out;

import java.util.Optional;

public interface TokenService {
    String issue(String username);
    Optional<String> subject(String token);
}
