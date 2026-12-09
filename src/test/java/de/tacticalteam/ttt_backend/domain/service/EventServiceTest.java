package de.tacticalteam.ttt_backend.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.tacticalteam.ttt_backend.domain.model.Event;
import de.tacticalteam.ttt_backend.domain.port.out.EventOutPort;

class EventServiceTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    private final EventOutPort eventSource = mock(EventOutPort.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-08T17:00:00Z"), ZoneOffset.UTC);
    private final EventService service = new EventService(eventSource, clock);

    @Test
    void returnsFutureEventsSortedAndLimited() {
        given(eventSource.fetchEvents(LocalDate.of(2026, 12, 8), LocalDate.of(2027, 1, 6))).willReturn(List.of(
            event(3, "2026-12-12T19:30"),
            event(1, "2026-12-08T17:00"),
            event(2, "2026-12-08T19:30"),
            event(4, "2026-12-20T19:30")));

        var events = service.getUpcomingEvents(2);

        assertThat(events).extracting(Event::id).containsExactly(2L, 3L);
    }

    private static Event event(long id, String localStart) {
        return new Event(id, "Event " + id, ZonedDateTime.of(LocalDateTime.parse(localStart), BERLIN), 3, "Coop", "https://example.test/" + id);
    }
}
