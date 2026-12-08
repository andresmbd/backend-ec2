package dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.mapper;

import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {
    public UserEntity toEntity(User user) {
        return new UserEntity(null, user.getUsername(), user.getPassword(), user.getRole());
    }

    public User toModel(UserEntity entity) {
        return new User(entity.getUsername(), entity.getPassword(), entity.getRole());
    }
}
