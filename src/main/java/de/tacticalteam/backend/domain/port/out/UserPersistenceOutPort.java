package de.tacticalteam.backend.domain.port.out;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import de.tacticalteam.backend.domain.model.user.User;

public interface UserPersistenceOutPort {

    List<User> getUsers(boolean includeUsersWithoutRoles);

    void updateUsersPartially(Map<User, List<UUID>> usersAndRoleIds);
}
