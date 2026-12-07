package dev.andres.login_with_ec2.infrastructure.adapter.in.rest.controller;

import dev.andres.login_with_ec2.application.port.in.RegisterUserUseCase;
import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.dto.UserRequest;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.dto.UserResponse;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.mapper.UserRestMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final RegisterUserUseCase registerUser;
    private final UserRestMapper mapper;

    public UserController(RegisterUserUseCase registerUser, UserRestMapper mapper) {
        this.registerUser = registerUser;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@RequestBody UserRequest request) {
        if (request == null || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username y password son requeridos");
        }
        try {
            User user = registerUser.register(mapper.toModel(request));
            return mapper.toResponse(user);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }
}
