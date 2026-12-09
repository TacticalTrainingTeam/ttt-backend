package de.tacticalteam.ttt_backend.domain.model;

import java.util.UUID;

public record Abteilung(UUID id, String name, String icon, String description) {
}
