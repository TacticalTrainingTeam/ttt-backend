package de.tacticalteam.backend.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;

import de.tacticalteam.backend.domain.model.user.User;
import de.tacticalteam.backend.domain.port.in.UserInPort;
import de.tacticalteam.backend.domain.port.out.UserPersistencePort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements UserInPort {

    private final UserPersistencePort userPersistencePort;

    public List<User> getUsers(boolean includeUsersWithoutRoles) {
        return userPersistencePort.getUsers(includeUsersWithoutRoles)
            .stream()
            .toList();
    }

    public List<User> getMembers() {
        return userPersistencePort.getUsers(false)
            .stream()
            .filter(User::isMember)
            .toList();
    }
}
