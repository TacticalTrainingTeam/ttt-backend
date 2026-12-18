package de.tacticalteam.backend.domain.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.tacticalteam.backend.domain.port.out.IdpPort;
import de.tacticalteam.backend.domain.port.out.RolePersistencePort;
import de.tacticalteam.backend.domain.port.out.UserPersistencePort;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdpSyncService {

    private final IdpPort idpPort;
    private final RolePersistencePort rolePersistencePort;
    private final UserPersistencePort userPersistencePort;

    @PostConstruct
    @Transactional
    void syncUsersWithIdp() {
        log.info("Starting synchronization of IDP users");
        try {
            var idpUsers = idpPort.fetchUsersAndRoleIds();
            var roles = rolePersistencePort.findAll();
            var users = idpUsers.entrySet()
                .stream()
                .map(entry -> {
                    var resultingRoles = roles.stream()
                        .filter(role -> entry.getValue()
                            .contains(role.id()))
                        .toList();
                    return entry.getKey()
                        .withRoles(resultingRoles);
                })
                .toList();
            userPersistencePort.saveAll(users);
            log.info("Finished synchronization of IDP users");
        } catch (Exception e) {
            log.error("Error during synchronization of IDP users", e);
        }
    }
}
