package de.tacticalteam.backend.domain.port.in;

import de.tacticalteam.backend.domain.model.event.Event;

import java.util.List;

public interface EventInPort {

    List<Event> getUpcomingEvents();
}
