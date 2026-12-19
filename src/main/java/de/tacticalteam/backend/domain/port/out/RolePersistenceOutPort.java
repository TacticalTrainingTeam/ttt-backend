package de.tacticalteam.backend.domain.port.out;

import java.util.List;

import org.jspecify.annotations.NonNull;

import de.tacticalteam.backend.domain.model.role.Role;

public interface RolePersistenceOutPort {

    @NonNull List<Role> findAll();

    void updateRolesPartially(List<Role> roles);

    void deleteAll(List<Role> roles);
}
