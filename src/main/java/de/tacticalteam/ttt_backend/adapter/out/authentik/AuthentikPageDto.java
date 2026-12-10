package de.tacticalteam.ttt_backend.adapter.out.authentik;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonProperty;

record AuthentikPageDto<T>(@Nullable PaginationDto pagination, @Nullable List<T> results) {

    record PaginationDto(int next) {
    }

    record UserDto(
        @Nullable Integer pk,
        @Nullable String uuid,
        @Nullable String name,
        @Nullable String avatar,
        @JsonProperty("date_joined") @Nullable OffsetDateTime dateJoined,
        @Nullable Set<UUID> groups,
        @Nullable Map<String, @Nullable Object> attributes) {
    }

    record SourceConnectionDto(@Nullable Integer user, @Nullable String identifier) {
    }
}
