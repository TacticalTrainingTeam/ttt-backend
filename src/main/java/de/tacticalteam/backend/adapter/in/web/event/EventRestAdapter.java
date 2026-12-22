package de.tacticalteam.backend.adapter.in.web.event;

import de.tacticalteam.backend.adapter.in.web.EventDto;
import de.tacticalteam.backend.adapter.in.web.EventsApi;
import de.tacticalteam.backend.domain.port.in.EventInPort;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@NullMarked
public class EventRestAdapter implements EventsApi {

    private final EventWebMapper eventWebMapper;
    private final EventInPort eventInPort;

    @Override
    public ResponseEntity<List<EventDto>> getUpcomingEvents() {
        return ResponseEntity.ok(eventWebMapper.toDto(eventInPort.getUpcomingEvents()));
    }
}
