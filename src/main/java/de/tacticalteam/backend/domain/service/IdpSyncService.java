package de.tacticalteam.backend.domain.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import de.tacticalteam.backend.domain.port.in.IdpSyncInPort;
import de.tacticalteam.backend.domain.port.out.IdpOutPort;
import de.tacticalteam.backend.domain.port.out.UserPersistenceOutPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdpSyncService implements IdpSyncInPort {

    private final IdpOutPort idpOutPort;
    private final UserPersistenceOutPort userPersistenceOutPort;

    @Transactional
    @Override
    public void syncUsers() {
        log.info("Starting synchronization of IDP users");
        var idpUsers = idpOutPort.getUsersAndRoleIds();
        userPersistenceOutPort.updateUsersPartially(idpUsers);
        log.info("Finished synchronization of IDP users");

    }
}
