package de.tacticalteam.backend.adapter.out.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import de.tacticalteam.backend.adapter.out.persistence.jpa.UserRepository;
import de.tacticalteam.backend.domain.model.user.User;
import de.tacticalteam.backend.domain.port.out.UserPersistencePort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserPersistencePort {

    private final UserRepository userRepository;

    @Override
    public void syncFromIdp(List<User> users) {
        users.forEach(user -> {
            userRepository.upsertFromIdp(user.id(),
                user.name(),
                user.avatarUrl(),
                user.steamId(),
                user.arma3Name());
            userRepository.deleteRolesOfUser(user.id());
            user.roles().forEach(role -> userRepository.insertUserRole(user.id(), role.id()));
        });
    }
}
