package de.tacticalteam.backend.adapter.in.web.event;

import de.tacticalteam.backend.adapter.in.web.EventDto;
import de.tacticalteam.backend.domain.model.event.Event;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper
public interface EventWebMapper {

    EventDto toDto(Event event);

    List<EventDto> toDto(List<Event> events);
}
