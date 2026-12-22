package de.tacticalteam.backend.adapter.out.event;

import de.tacticalteam.backend.adapter.out.event.slotbot.api.EventsApi;
import de.tacticalteam.backend.domain.model.event.Event;
import de.tacticalteam.backend.domain.port.out.EventOutPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SlotbotAdapter implements EventOutPort {

    private final EventsApi eventsApi;
    private final EventSlotbotMapper eventSlotbotMapper;

    @Override
    public List<Event> getUpcomingEvents() {

        var response = eventsApi.getEvents(LocalDate.now(),
            LocalDate.now()
                .plusDays(30));
        var nonHiddenEvents = Optional.ofNullable(response.getBody())
            .orElse(List.of())
            .stream()
            .filter(eventApiIdDto -> Boolean.FALSE.equals(eventApiIdDto.hidden()))
            .toList();

        return eventSlotbotMapper.toDomain(nonHiddenEvents);
    }
}
