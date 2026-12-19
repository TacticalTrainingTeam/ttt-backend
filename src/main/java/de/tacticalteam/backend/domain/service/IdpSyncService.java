package de.tacticalteam.backend.domain.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.port.in.IdpSyncInPort;
import de.tacticalteam.backend.domain.port.out.IdpOutPort;
import de.tacticalteam.backend.domain.port.out.RolePersistenceOutPort;
import de.tacticalteam.backend.domain.port.out.UserPersistenceOutPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdpSyncService implements IdpSyncInPort {

    private final IdpOutPort idpOutPort;
    private final RolePersistenceOutPort rolePersistenceOutPort;
    private final UserPersistenceOutPort userPersistenceOutPort;

    @Transactional
    @Override
    public void syncRolesAndUsers() {
        log.info("Starting synchronization of IDP roles and users");
        var idpUsers = idpOutPort.getUsersAndRoleIds();
        var idpRoles = idpOutPort.getRoles();
        var idpRoleIds = idpRoles.stream()
            .map(Role::id)
            .toList();
        var rolesToDelete = rolePersistenceOutPort.findAll()
            .stream()
            .filter(role -> !idpRoleIds.contains(role.id()))
            .toList();
        rolePersistenceOutPort.deleteAll(rolesToDelete);
        rolePersistenceOutPort.updateRolesPartially(idpRoles);
        userPersistenceOutPort.updateUsersPartially(idpUsers);
        log.info("Finished synchronization of IDP roles and users");

    }
}
