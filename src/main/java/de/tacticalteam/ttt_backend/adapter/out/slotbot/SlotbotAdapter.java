package de.tacticalteam.ttt_backend.adapter.out.slotbot;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import de.tacticalteam.ttt_backend.configuration.SlotbotProperties;
import de.tacticalteam.ttt_backend.domain.model.Event;
import de.tacticalteam.ttt_backend.domain.port.out.EventOutPort;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
class SlotbotAdapter implements EventOutPort {

    static final String EVENTS_CACHE = "events";

    private static final ParameterizedTypeReference<List<SlotbotEventDto>> EVENT_LIST = new ParameterizedTypeReference<>() {
    };
    private static final Pattern NUMBER = Pattern.compile("\\d{1,3}");

    private final RestClient restClient;
    private final String eventUrlTemplate;
    private final ZoneId zoneId;
    private final boolean configured;

    SlotbotAdapter(RestClient.Builder builder, SlotbotProperties properties) {
        this.restClient = builder
            .baseUrl(properties.baseUrl())
            .defaultHeader("slotbot-auth-token", properties.apiToken())
            .defaultHeader(HttpHeaders.USER_AGENT, properties.userAgent())
            .build();
        this.eventUrlTemplate = properties.eventUrlTemplate();
        this.zoneId = properties.zoneId();
        this.configured = !properties.apiToken().isBlank();
        if (!configured) {
            log.warn("SLOTBOT_API_TOKEN is not set, upcoming events stay empty");
        }
    }

    @Override
    @Cacheable(EVENTS_CACHE)
    public List<Event> fetchEvents(LocalDate start, LocalDate end) {
        if (!configured) {
            return List.of();
        }
        var events = restClient.get()
            .uri(uri -> uri.path("/events")
                .queryParam("start", start)
                .queryParam("end", end)
                .build())
            .retrieve()
            .body(EVENT_LIST);
        if (events == null) {
            return List.of();
        }
        return events.stream()
            .map(this::toDomain)
            .flatMap(Optional::stream)
            .toList();
    }

    private Optional<Event> toDomain(SlotbotEventDto event) {
        var dateTime = event.dateTime();
        if (dateTime == null || Boolean.TRUE.equals(event.hidden())) {
            return Optional.empty();
        }
        var name = event.name();
        var eventType = event.eventType();
        return Optional.of(new Event(
            event.id(),
            name == null ? "" : name,
            dateTime.atOffset(ZoneOffset.UTC).atZoneSameInstant(zoneId),
            durationHours(event.missionLength()),
            eventType == null ? null : eventType.name(),
            UriComponentsBuilder.fromUriString(eventUrlTemplate).buildAndExpand(event.id()).toUriString()));
    }

    static @Nullable Integer durationHours(@Nullable String missionLength) {
        if (missionLength == null) {
            return null;
        }
        var max = NUMBER.matcher(missionLength)
            .results()
            .mapToInt(match -> Integer.parseInt(match.group()))
            .max();
        return max.isPresent() ? max.getAsInt() : null;
    }
}
