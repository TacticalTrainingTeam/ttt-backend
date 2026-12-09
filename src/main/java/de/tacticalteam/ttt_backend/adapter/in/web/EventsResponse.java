package de.tacticalteam.ttt_backend.adapter.in.web;

import java.time.LocalDate;
import java.util.List;

import org.jspecify.annotations.Nullable;

record EventsResponse(List<EventDto> events) {

    record EventDto(
        String id,
        String title,
        LocalDate date,
        String startTime,
        @Nullable Integer durationHours,
        @Nullable String type,
        String eventUrl) {
    }
}
