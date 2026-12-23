package de.tacticalteam.backend.adapter.out.persistence;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;
import de.tacticalteam.backend.adapter.out.persistence.jpa.UserRepository;
import de.tacticalteam.backend.adapter.out.persistence.jpa.mapping.UserJpaMapper;
import de.tacticalteam.backend.domain.model.user.User;
import de.tacticalteam.backend.domain.port.out.UserPersistenceOutPort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserPersistenceOutPort {

    private final UserRepository userRepository;
    private final UserJpaMapper userJpaMapper;

    @Override
    public List<User> getUsers(boolean includeUsersWithoutRoles) {
        return includeUsersWithoutRoles ?
            userJpaMapper.toDomain(userRepository.findAll()) :
            userJpaMapper.toDomain(userRepository.findAllByRolesNotEmpty());
    }

    @Override
    public void updateUsersPartially(Map<User, List<UUID>> usersAndRoleIds) {
        usersAndRoleIds.forEach((user, roleIds) -> {
            userRepository.upsertPartialUser(user.id(), user.name(), user.avatarUrl(), user.steamId(), user.arma3Name(), user.memberSince());
            userRepository.deleteRolesOfUser(user.id());
            if (!roleIds.isEmpty()) {
                userRepository.insertUserRoles(user.id(), roleIds);
            }
        });
    }
}
