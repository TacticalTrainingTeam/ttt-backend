package de.tacticalteam.ttt_backend.domain.model;

import java.time.ZonedDateTime;

import org.jspecify.annotations.Nullable;

public record Event(long id, String title, ZonedDateTime start, @Nullable Integer durationHours, @Nullable String type, String url) {
}
