package de.tacticalteam.backend.domain.model.user;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import de.tacticalteam.backend.domain.model.badge.Badge;
import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.model.role.RoleType;

@NullMarked
public record User(UUID id,
                   String name,
                   List<Role> roles,
                   List<Badge> badges,
                   @Nullable String avatarUrl,
                   @Nullable LocalDate memberSince,
                   @Nullable String steamId,
                   @Nullable String arma3Name) {

    @Nullable
    public Role rank() {
        return roles.stream()
            .filter(role -> role.type() == RoleType.RANK)
            .min(Comparator.comparing(Role::code))
            .orElse(null);
    }

    public boolean isMember() {
        return Optional.ofNullable(rank())
            .map(Role::isMemberRole)
            .orElse(false);
    }
}
