package de.tacticalteam.backend.adapter.out.user;

import org.springframework.stereotype.Component;

import de.tacticalteam.backend.adapter.out.authentik.api.CoreApi;
import de.tacticalteam.backend.adapter.out.authentik.api.SourcesApi;
import de.tacticalteam.backend.adapter.out.user.jpa.UserRepository;
import de.tacticalteam.backend.domain.port.out.UserOutPort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserOutAdapter implements UserOutPort {

    private final CoreApi coreApi;
    private final SourcesApi sourcesApi;

    private final UserRepository userRepository;

    @Override
    public void syncUsersWithIdp() {
        // TODO
    }
}
