package de.tacticalteam.backend.adapter.out.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import de.tacticalteam.backend.adapter.out.persistence.jpa.UserRepository;
import de.tacticalteam.backend.adapter.out.persistence.jpa.mapping.UserMapper;
import de.tacticalteam.backend.domain.model.user.User;
import de.tacticalteam.backend.domain.port.out.UserPersistencePort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserPersistencePort {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public void saveAll(List<User> users) {
        userRepository.saveAll(userMapper.toEntity(users));
    }
}
