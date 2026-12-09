package de.tacticalteam.ttt_backend.domain.port.out;

import java.time.LocalDate;
import java.util.List;

import de.tacticalteam.ttt_backend.domain.model.Event;

public interface EventOutPort {

    List<Event> fetchEvents(LocalDate start, LocalDate end);
}
