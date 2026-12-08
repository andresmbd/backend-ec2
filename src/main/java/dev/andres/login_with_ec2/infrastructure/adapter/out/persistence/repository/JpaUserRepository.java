package dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.repository;

import dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import dev.andres.login_with_ec2.domain.enums.Role;

import java.util.Optional;

public interface JpaUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);

    @Modifying
    @Query("update UserEntity u set u.role = :role where u.username = :username")
    int updateRoleByUsername(@Param("username") String username, @Param("role") Role role);
}
