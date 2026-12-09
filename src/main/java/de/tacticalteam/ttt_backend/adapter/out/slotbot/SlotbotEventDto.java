package de.tacticalteam.ttt_backend.adapter.out.slotbot;

import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

record SlotbotEventDto(
    long id,
    @Nullable String name,
    @Nullable LocalDateTime dateTime,
    @Nullable String missionLength,
    @Nullable EventTypeDto eventType,
    @Nullable Boolean hidden) {

    record EventTypeDto(@Nullable String name) {
    }
}
