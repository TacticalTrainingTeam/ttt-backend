package de.tacticalteam.backend.domain.model.users;

import java.util.UUID;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record Badge(UUID id, String name, @Nullable String description, @Nullable String imageReference, int weight) {
}
