package de.tacticalteam.ttt_backend.domain.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import de.tacticalteam.ttt_backend.domain.model.Event;
import de.tacticalteam.ttt_backend.domain.port.in.EventInPort;
import de.tacticalteam.ttt_backend.domain.port.out.EventOutPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventService implements EventInPort {

    private static final int LOOKAHEAD_DAYS = 29;

    private final EventOutPort eventSource;
    private final Clock clock;

    @Override
    public List<Event> getUpcomingEvents(int limit) {
        var today = LocalDate.now(clock.withZone(ZoneOffset.UTC));
        var now = ZonedDateTime.now(clock);
        return eventSource.fetchEvents(today, today.plusDays(LOOKAHEAD_DAYS))
            .stream()
            .filter(event -> !event.start().isBefore(now))
            .sorted(Comparator.comparing(Event::start))
            .limit(limit)
            .toList();
    }
}
