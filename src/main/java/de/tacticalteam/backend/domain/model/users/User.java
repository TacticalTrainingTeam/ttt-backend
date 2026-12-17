package de.tacticalteam.backend.domain.model.users;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import de.tacticalteam.backend.domain.model.roles.Role;
import de.tacticalteam.backend.domain.model.roles.RoleType;

@NullMarked
public record User(UUID id,
                   String name,
                   List<Role> roles,
                   List<Badge> badges,
                   @Nullable String avatarUrl,
                   @Nullable LocalDate memberSince,
                   @Nullable String discordId,
                   @Nullable String steamId) {

    @Nullable
    public Role rank() {
        return roles.stream()
            .filter(role -> role.type() == RoleType.RANK)
            .min(Comparator.comparing(Role::code))
            .orElse(null);
    }

    public boolean isMember() {
        return rank() != null && rank().isMemberRole();
    }
}
