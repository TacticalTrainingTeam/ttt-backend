package de.tacticalteam.backend.domain.port.out;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.NonNull;

import de.tacticalteam.backend.domain.model.user.User;

public interface IdpOutPort {

    @NonNull Map<User, List<UUID>> getUsersAndRoleIds();
}
