package dev.andres.login_with_ec2.infrastructure.adapter.in.rest.dto;

import dev.andres.login_with_ec2.domain.enums.Role;

public record UserResponse(String username, Role role) { }
