package de.tacticalteam.backend.adapter.out.event;

import de.tacticalteam.backend.adapter.out.event.slotbot.model.EventApiIdDto;
import de.tacticalteam.backend.domain.model.event.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Mapper
public abstract class EventSlotbotMapper {

    private final static String URL_TEMPLATE = "https://events.tacticalteam.de/events/{id}";

    @Mapping(target = "slotbotId", source = "id")
    @Mapping(target = "name", source = "name", qualifiedByName = "mapName")
    @Mapping(target = "tags", source = "name", qualifiedByName = "mapTags")
    @Mapping(target = "startsAt", source = "dateTime")
    @Mapping(target = "type", source = "eventType.name")
    @Mapping(target = "url", source = "id", qualifiedByName = "mapUrl")
    abstract Event toDomain(EventApiIdDto eventApiIdDto);

    abstract List<Event> toDomain(List<EventApiIdDto> eventApiIdDtos);

    @Named("mapName")
    String mapName(String name) {
        // TODO
        return name;
    }

    @Named("mapTags")
    List<String> mapTags(String name) {
        // TODO
        return List.of();
    }

    @Named("mapUrl")
    URI mapUrl(long id) {
        return URI.create(URL_TEMPLATE.replace("{id}", String.valueOf(id)));
    }

    OffsetDateTime mapDateTime(LocalDateTime dateTime) {
        return OffsetDateTime.of(dateTime, ZoneOffset.UTC);
    }
}
