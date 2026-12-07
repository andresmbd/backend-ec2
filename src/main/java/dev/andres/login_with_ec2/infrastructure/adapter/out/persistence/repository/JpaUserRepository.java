package dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.repository;

import dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
}
