package de.tacticalteam.ttt_backend.domain.model;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

public record DirectoryMember(
    String externalId,
    String name,
    Rank rank,
    @Nullable String avatar,
    @Nullable LocalDate memberSince,
    Set<UUID> groupIds) {
}
