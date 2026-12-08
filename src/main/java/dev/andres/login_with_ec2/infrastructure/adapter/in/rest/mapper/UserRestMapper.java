package dev.andres.login_with_ec2.infrastructure.adapter.in.rest.mapper;

import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.domain.enums.Role;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.dto.UserRequest;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserRestMapper {
    public User toModel(UserRequest request) {
        return new User(request.username(), request.password(), Role.CUSTOMER);
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getUsername(), user.getRole());
    }
}
