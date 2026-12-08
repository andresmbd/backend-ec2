package dev.andres.login_with_ec2.infrastructure.adapter.in.rest.controller;

import dev.andres.login_with_ec2.application.port.in.RegisterUserUseCase;
import dev.andres.login_with_ec2.application.port.in.ListUsersUseCase;
import dev.andres.login_with_ec2.application.port.in.ValidateTokenUseCase;
import dev.andres.login_with_ec2.domain.enums.Role;
import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.dto.UserRequest;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.dto.UserResponse;
import dev.andres.login_with_ec2.infrastructure.adapter.in.rest.mapper.UserRestMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final RegisterUserUseCase registerUser;
    private final ListUsersUseCase listUsers;
    private final ValidateTokenUseCase validateToken;
    private final UserRestMapper mapper;

    public UserController(RegisterUserUseCase registerUser, ListUsersUseCase listUsers,
                          ValidateTokenUseCase validateToken, UserRestMapper mapper) {
        this.registerUser = registerUser;
        this.listUsers = listUsers;
        this.validateToken = validateToken;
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

    @GetMapping
    public List<UserResponse> list(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token requerido");
        }
        String username = validateToken.validate(authorization.substring(7))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido o expirado"));
        boolean isAdmin = listUsers.findUserByUsername(username)
                .map(user -> user.getRole() == Role.ADMIN)
                .orElse(false);
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere el rol ADMIN");
        }
        return listUsers.listUsers().stream().map(mapper::toResponse).toList();
    }
}
