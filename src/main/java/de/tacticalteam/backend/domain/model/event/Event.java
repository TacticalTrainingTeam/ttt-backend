package de.tacticalteam.backend.domain.model.event;

import org.jspecify.annotations.NullMarked;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

@NullMarked
public record Event(long slotbotId, String name, List<String> tags, OffsetDateTime startsAt, String type, URI url) {
}
