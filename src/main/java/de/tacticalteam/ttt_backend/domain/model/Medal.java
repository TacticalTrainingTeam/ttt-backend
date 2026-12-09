package de.tacticalteam.ttt_backend.domain.model;

import java.util.UUID;

public record Medal(UUID id, String name, String image, String description, boolean ribbon) {
}
