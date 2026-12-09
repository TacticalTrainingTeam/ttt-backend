package de.tacticalteam.ttt_backend.domain.port.in;

import java.util.List;

import de.tacticalteam.ttt_backend.domain.model.Event;

public interface EventInPort {

    List<Event> getUpcomingEvents(int limit);
}
