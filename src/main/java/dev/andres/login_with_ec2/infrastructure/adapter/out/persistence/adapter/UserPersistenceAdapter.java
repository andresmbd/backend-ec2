package dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.adapter;

import dev.andres.login_with_ec2.application.port.out.UserRepositoryPort;
import dev.andres.login_with_ec2.domain.model.User;
import dev.andres.login_with_ec2.domain.enums.Role;
import dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import dev.andres.login_with_ec2.infrastructure.adapter.out.persistence.repository.JpaUserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.List;

@Repository
public class UserPersistenceAdapter implements UserRepositoryPort {
    private final JpaUserRepository repository;
    private final UserPersistenceMapper mapper;

    public UserPersistenceAdapter(JpaUserRepository repository, UserPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return repository.findByUsername(username).map(mapper::toModel);
    }

    @Override
    public List<User> findAll() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }

    @Override
    public User save(User user) {
        return mapper.toModel(repository.save(mapper.toEntity(user)));
    }

    @Override
    @Transactional
    public void updateRole(String username, Role role) {
        repository.updateRoleByUsername(username, role);
    }
}
