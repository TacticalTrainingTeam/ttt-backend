package de.tacticalteam.backend.domain.port.out;

import de.tacticalteam.backend.domain.model.event.Event;

import java.util.List;

public interface EventOutPort {

    List<Event> getUpcomingEvents();
}
