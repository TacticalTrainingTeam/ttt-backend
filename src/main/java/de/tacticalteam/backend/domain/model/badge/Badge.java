package de.tacticalteam.backend.domain.model.badge;

import java.util.UUID;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record Badge(UUID id, BadgeType type, String name, @Nullable String description, @Nullable String imageReference, int weight) {
}
