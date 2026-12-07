package dev.andres.login_with_ec2.application.port.in;

import dev.andres.login_with_ec2.domain.model.User;

public interface RegisterUserUseCase {
    User register(User user);
}
