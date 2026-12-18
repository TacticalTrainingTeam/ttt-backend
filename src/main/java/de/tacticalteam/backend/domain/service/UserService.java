package de.tacticalteam.backend.domain.service;

import java.util.List;

import org.springframework.stereotype.Service;

import de.tacticalteam.backend.domain.model.user.User;
import de.tacticalteam.backend.domain.port.out.UserPersistencePort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserPersistencePort userPersistencePort;

    public List<User> getUsersWithRank() {
        return userPersistencePort.getAllUsersWithRoles()
            .stream()
            .filter(User::hasRank)
            .toList();
    }

    public List<User> getMembers() {
        return userPersistencePort.getAllUsersWithRoles()
            .stream()
            .filter(User::isMember)
            .toList();
    }
}
