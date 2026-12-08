package dev.andres.login_with_ec2.infrastructure.adapter.in.rest.controller;

import dev.andres.login_with_ec2.application.port.in.LoginUseCase;
import dev.andres.login_with_ec2.application.port.in.ValidateTokenUseCase;
import dev.andres.login_with_ec2.domain.exception.InvalidCredentialsException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final LoginUseCase login;
    private final ValidateTokenUseCase validateToken;

    public AuthController(LoginUseCase login, ValidateTokenUseCase validateToken) {
        this.login = login;
        this.validateToken = validateToken;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        if (request == null || request.username() == null || request.password() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username y password son requeridos");
        try { 
            return new LoginResponse("Bearer", login.login(request.username(), request.password())); 
        }
        catch (InvalidCredentialsException e) { 
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage()); 
        }
    }

    @GetMapping("/me")
    public UserResponse me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token requerido");
        String username = validateToken.validate(authorization.substring(7)).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido o expirado"));
        return new UserResponse(username);
    }

    public record LoginRequest(String username, String password) { }
    public record LoginResponse(String tokenType, String accessToken) { }
    public record UserResponse(String username) { }
}
