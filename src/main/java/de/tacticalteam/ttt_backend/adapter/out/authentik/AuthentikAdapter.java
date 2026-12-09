package de.tacticalteam.ttt_backend.adapter.out.authentik;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import de.tacticalteam.ttt_backend.adapter.out.authentik.AuthentikUserPageDto.UserDto;
import de.tacticalteam.ttt_backend.configuration.AuthentikProperties;
import de.tacticalteam.ttt_backend.domain.model.DirectoryMember;
import de.tacticalteam.ttt_backend.domain.model.Rank;
import de.tacticalteam.ttt_backend.domain.port.out.MemberDirectoryOutPort;

@Component
@ConditionalOnBooleanProperty("ttt.member-sync.enabled")
class AuthentikAdapter implements MemberDirectoryOutPort {

    private static final int PAGE_SIZE = 100;
    private static final int MAX_PAGES = 50;
    private static final Set<String> BLOCKED_AVATAR_HOSTS = Set.of("gravatar.com", "www.gravatar.com", "secure.gravatar.com");

    private final RestClient restClient;
    private final Map<UUID, Rank> rankByGroupId;

    AuthentikAdapter(RestClient.Builder builder, AuthentikProperties properties) {
        if (properties.baseUrl().isBlank() || properties.apiToken().isBlank()) {
            throw new IllegalStateException("Member sync is enabled but AUTHENTIK_BASE_URL or AUTHENTIK_BEARER_TOKEN is not set");
        }
        this.restClient = builder
            .baseUrl(properties.baseUrl())
            .defaultHeaders(headers -> headers.setBearerAuth(properties.apiToken()))
            .build();
        this.rankByGroupId = properties.rankGroups()
            .entrySet()
            .stream()
            .collect(Collectors.toUnmodifiableMap(Map.Entry::getValue, Map.Entry::getKey));
    }

    @Override
    public List<DirectoryMember> fetchMembers() {
        if (rankByGroupId.isEmpty()) {
            throw new IllegalStateException("No Authentik rank groups configured");
        }
        var members = new ArrayList<DirectoryMember>();
        var page = 1;
        for (var fetched = 0; page > 0 && fetched < MAX_PAGES; fetched++) {
            var response = fetchPage(page);
            var results = response == null ? null : response.results();
            if (response == null || results == null) {
                throw new IllegalStateException("Empty response from Authentik");
            }
            for (var user : results) {
                toDirectoryMember(user).ifPresent(members::add);
            }
            var pagination = response.pagination();
            page = pagination == null ? 0 : pagination.next();
        }
        return members;
    }

    private @Nullable AuthentikUserPageDto fetchPage(int page) {
        return restClient.get()
            .uri(uri -> uri.path("/core/users/")
                .queryParam("groups_by_pk", rankByGroupId.keySet().toArray())
                .queryParam("is_active", true)
                .queryParam("page", page)
                .queryParam("page_size", PAGE_SIZE)
                .build())
            .retrieve()
            .body(AuthentikUserPageDto.class);
    }

    private Optional<DirectoryMember> toDirectoryMember(UserDto user) {
        var uuid = user.uuid();
        var name = displayName(user);
        var groups = user.groups();
        if (uuid == null || name == null || groups == null) {
            return Optional.empty();
        }
        var groupIds = Set.copyOf(groups);
        var dateJoined = user.dateJoined();
        return highestRank(groupIds).map(rank -> new DirectoryMember(
            uuid,
            name,
            rank,
            safeAvatar(user.avatar()),
            dateJoined == null ? null : dateJoined.toLocalDate(),
            groupIds));
    }

    private Optional<Rank> highestRank(Set<UUID> groupIds) {
        return groupIds.stream()
            .filter(rankByGroupId::containsKey)
            .map(rankByGroupId::get)
            .min(Comparator.naturalOrder());
    }

    private static @Nullable String displayName(UserDto user) {
        var name = user.name();
        return name == null || name.isBlank() ? null : name.strip();
    }

    static @Nullable String safeAvatar(@Nullable String avatar) {
        if (avatar == null || avatar.isBlank()) {
            return null;
        }
        try {
            var uri = URI.create(avatar.strip());
            var host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || BLOCKED_AVATAR_HOSTS.contains(host.toLowerCase(Locale.ROOT))) {
                return null;
            }
            return uri.toString();
        } catch (IllegalArgumentException _) {
            return null;
        }
    }
}
