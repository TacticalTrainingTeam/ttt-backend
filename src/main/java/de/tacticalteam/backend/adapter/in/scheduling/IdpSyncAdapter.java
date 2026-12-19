package de.tacticalteam.backend.adapter.in.scheduling;

import java.util.concurrent.TimeUnit;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import de.tacticalteam.backend.domain.port.in.IdpSyncInPort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class IdpSyncAdapter {

    private final IdpSyncInPort idpSyncInPort;

    @Scheduled(fixedRate = 600, initialDelay = 10, timeUnit = TimeUnit.SECONDS)
    public void syncRolesAndUsers() {
        idpSyncInPort.syncRolesAndUsers();
    }
}
