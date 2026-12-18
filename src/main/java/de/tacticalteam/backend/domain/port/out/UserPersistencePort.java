package de.tacticalteam.backend.domain.port.out;

import java.util.List;

import de.tacticalteam.backend.domain.model.user.User;

public interface UserPersistencePort {
    void saveAll(List<User> users);
}
