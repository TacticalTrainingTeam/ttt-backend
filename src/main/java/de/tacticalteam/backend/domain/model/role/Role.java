package de.tacticalteam.backend.domain.model.role;

import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record Role(UUID id, RoleCode code, RoleType type, String name, @Nullable String description, @Nullable String imageReference) {

    private static final Set<RoleCode> MEMBER_ROLES = Set.of(RoleCode.OFFIZIER, RoleCode.UNTEROFFIZIER, RoleCode.VETERAN, RoleCode.SOLDAT);

    public boolean isMemberRole() {
        return MEMBER_ROLES.contains(code);
    }

    public int weight() {
        return code.ordinal();
    }
}
