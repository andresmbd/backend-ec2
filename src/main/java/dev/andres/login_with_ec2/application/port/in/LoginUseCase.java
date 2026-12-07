package dev.andres.login_with_ec2.application.port.in;

public interface LoginUseCase {
    String login(String username, String password);
}
