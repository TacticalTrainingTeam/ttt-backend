package de.tacticalteam.ttt_backend.adapter.in.web;

import java.time.format.DateTimeFormatter;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import de.tacticalteam.ttt_backend.adapter.in.web.EventsResponse.EventDto;
import de.tacticalteam.ttt_backend.domain.model.Event;
import de.tacticalteam.ttt_backend.domain.port.in.EventInPort;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
class EventController {

    private static final DateTimeFormatter START_TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final EventInPort eventInPort;

    @GetMapping("/upcoming")
    EventsResponse upcoming(@RequestParam(defaultValue = "5") @Min(1) @Max(20) int limit) {
        var events = eventInPort.getUpcomingEvents(limit)
            .stream()
            .map(EventController::toDto)
            .toList();
        return new EventsResponse(events);
    }

    private static EventDto toDto(Event event) {
        return new EventDto(
            String.valueOf(event.id()),
            event.title(),
            event.start().toLocalDate(),
            event.start().format(START_TIME),
            event.durationHours(),
            event.type(),
            event.url());
    }
}
