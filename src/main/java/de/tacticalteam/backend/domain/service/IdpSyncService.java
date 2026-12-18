package de.tacticalteam.backend.domain.service;

import java.util.concurrent.TimeUnit;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.tacticalteam.backend.domain.model.user.Role;
import de.tacticalteam.backend.domain.port.out.IdpPort;
import de.tacticalteam.backend.domain.port.out.RolePersistencePort;
import de.tacticalteam.backend.domain.port.out.UserPersistencePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdpSyncService {

    private final IdpPort idpPort;
    private final RolePersistencePort rolePersistencePort;
    private final UserPersistencePort userPersistencePort;

    @Scheduled(fixedRate = 600, initialDelay = 10, timeUnit = TimeUnit.SECONDS)
    @Transactional
    void syncRolesAndUsersWithIdp() {
        log.info("Starting synchronization of IDP roles and users");
        try {
            var idpUsers = idpPort.getUsersAndRoleIds();
            var idpRoles = idpPort.getRoles();
            var idpRoleIds = idpRoles.stream()
                .map(Role::id)
                .toList();
            var rolesToDelete = rolePersistencePort.findAll()
                .stream()
                .filter(role -> !idpRoleIds.contains(role.id()))
                .toList();
            rolePersistencePort.deleteAll(rolesToDelete);
            rolePersistencePort.syncFromIdp(idpRoles);

            var users = idpUsers.entrySet()
                .stream()
                .map(entry -> {
                    var resultingRoles = idpRoles.stream()
                        .filter(role -> entry.getValue()
                            .contains(role.id()))
                        .toList();
                    return entry.getKey()
                        .withRoles(resultingRoles);
                })
                .toList();
            userPersistencePort.syncFromIdp(users);
            log.info("Finished synchronization of IDP roles and users");
        } catch (Exception e) {
            log.error("Error during synchronization of IDP roles and users", e);
        }
    }
}
