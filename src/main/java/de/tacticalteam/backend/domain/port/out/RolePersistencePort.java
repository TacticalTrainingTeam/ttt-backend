package de.tacticalteam.backend.domain.port.out;

import java.util.List;

import org.jspecify.annotations.NonNull;

import de.tacticalteam.backend.domain.model.user.Role;

public interface RolePersistencePort {

    @NonNull List<Role> findAll();

    void syncFromIdp(List<Role> roles);

    void deleteAll(List<Role> roles);
}
