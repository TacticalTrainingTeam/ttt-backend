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
import java.util.regex.Pattern;

@Mapper
public abstract class EventSlotbotMapper {

    private final static String URL_TEMPLATE = "https://events.tacticalteam.de/events/{id}";

    /**
     * Matches a single tag, e.g. "[Coop]". [TTT] is ignored.
     */
    private final static Pattern TAG = Pattern.compile("\\[(?!TTT])([^\\[\\]]+)]");

    /**
     * Matches the block of brackets at the end of the name, which must be preceded by some other text.
     */
    private final static Pattern TAG_BLOCK = Pattern.compile("(?<=\\S)(?:\\s*\\[[^\\[\\]]+])+\\s*$");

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
        return TAG_BLOCK.matcher(name)
            .replaceFirst("")
            .strip();
    }

    @Named("mapTags")
    List<String> mapTags(String name) {
        return TAG_BLOCK.matcher(name)
            .results()
            .flatMap(tagBlock -> TAG.matcher(tagBlock.group())
                .results())
            .map(tag -> tag.group(1)
                .strip())
            .toList();
    }

    @Named("mapUrl")
    URI mapUrl(long id) {
        return URI.create(URL_TEMPLATE.replace("{id}", String.valueOf(id)));
    }

    OffsetDateTime mapDateTime(LocalDateTime dateTime) {
        return OffsetDateTime.of(dateTime, ZoneOffset.UTC);
    }
}
