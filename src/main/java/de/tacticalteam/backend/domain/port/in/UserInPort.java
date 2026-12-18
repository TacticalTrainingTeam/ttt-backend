package de.tacticalteam.backend.domain.port.in;

import java.util.List;

import de.tacticalteam.backend.domain.model.user.User;

public interface UserInPort {

    List<User> getUsers(boolean includeUsersWithoutRoles);
}
