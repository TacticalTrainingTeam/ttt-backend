package de.tacticalteam.backend.domain.service;

import de.tacticalteam.backend.domain.model.event.Event;
import de.tacticalteam.backend.domain.port.in.EventInPort;
import de.tacticalteam.backend.domain.port.out.EventOutPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService implements EventInPort {

    private final EventOutPort eventOutPort;

    @Override
    public List<Event> getUpcomingEvents() {
        // Slotbot returns them unsorted
        return eventOutPort.getUpcomingEvents()
            .stream()
            .sorted(Comparator.comparing(Event::startsAt))
            .toList();
    }
}
