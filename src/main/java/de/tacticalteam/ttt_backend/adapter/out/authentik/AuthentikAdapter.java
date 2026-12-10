package de.tacticalteam.ttt_backend.adapter.out.authentik;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

import de.tacticalteam.ttt_backend.adapter.out.authentik.AuthentikPageDto.SourceConnectionDto;
import de.tacticalteam.ttt_backend.adapter.out.authentik.AuthentikPageDto.UserDto;
import de.tacticalteam.ttt_backend.configuration.AuthentikProperties;
import de.tacticalteam.ttt_backend.domain.model.DirectoryMember;
import de.tacticalteam.ttt_backend.domain.model.Rank;
import de.tacticalteam.ttt_backend.domain.model.SquadMember;
import de.tacticalteam.ttt_backend.domain.port.out.MemberDirectoryOutPort;
import de.tacticalteam.ttt_backend.domain.port.out.SquadDirectoryOutPort;

@Component
@ConditionalOnBooleanProperty("ttt.member-sync.enabled")
class AuthentikAdapter implements MemberDirectoryOutPort, SquadDirectoryOutPort {

    private static final int PAGE_SIZE = 100;
    private static final int MAX_PAGES = 50;
    private static final Set<String> BLOCKED_AVATAR_HOSTS = Set.of("gravatar.com", "www.gravatar.com", "secure.gravatar.com");
    private static final String STEAM_SOURCE = "steam";
    private static final Pattern STEAM_OPEN_ID = Pattern.compile("https://steamcommunity\\.com/openid/id/(\\d+)");
    private static final ParameterizedTypeReference<AuthentikPageDto<UserDto>> USER_PAGE = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<AuthentikPageDto<SourceConnectionDto>> CONNECTION_PAGE = new ParameterizedTypeReference<>() {
    };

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
        return fetchUsers().stream()
            .map(this::toDirectoryMember)
            .flatMap(Optional::stream)
            .toList();
    }

    @Override
    public List<SquadMember> fetchSquadMembers() {
        var steamIdByUser = new HashMap<Integer, String>();
        var connections = fetchAll(uri -> uri.path("/sources/user_connections/all/").queryParam("source__slug", STEAM_SOURCE), CONNECTION_PAGE);
        for (var connection : connections) {
            var user = connection.user();
            var identifier = connection.identifier();
            var matcher = identifier == null ? null : STEAM_OPEN_ID.matcher(identifier);
            if (user != null && matcher != null && matcher.matches()) {
                steamIdByUser.put(user, matcher.group(1));
            }
        }
        return fetchUsers().stream()
            .map(user -> toSquadMember(user, steamIdByUser))
            .flatMap(Optional::stream)
            .toList();
    }

    private List<UserDto> fetchUsers() {
        if (rankByGroupId.isEmpty()) {
            throw new IllegalStateException("No Authentik rank groups configured");
        }
        return fetchAll(uri -> uri.path("/core/users/")
            .queryParam("groups_by_pk", rankByGroupId.keySet().toArray())
            .queryParam("is_active", true), USER_PAGE);
    }

    private <T> List<T> fetchAll(UnaryOperator<UriBuilder> query, ParameterizedTypeReference<AuthentikPageDto<T>> pageType) {
        var items = new ArrayList<T>();
        var page = 1;
        for (var fetched = 0; page > 0 && fetched < MAX_PAGES; fetched++) {
            var current = page;
            var response = restClient.get()
                .uri(uri -> query.apply(uri).queryParam("page", current).queryParam("page_size", PAGE_SIZE).build())
                .retrieve()
                .body(pageType);
            var results = response == null ? null : response.results();
            if (response == null || results == null) {
                throw new IllegalStateException("Empty response from Authentik");
            }
            items.addAll(results);
            var pagination = response.pagination();
            page = pagination == null ? 0 : pagination.next();
        }
        return items;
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

    private Optional<SquadMember> toSquadMember(UserDto user, Map<Integer, String> steamIdByUser) {
        var steamId = user.pk() == null ? null : steamIdByUser.get(user.pk());
        var arma3Name = arma3Name(user);
        var nick = arma3Name != null ? arma3Name : displayName(user);
        var groups = user.groups();
        if (steamId == null || nick == null || groups == null) {
            return Optional.empty();
        }
        return highestRank(groups).map(rank -> new SquadMember(steamId, nick, rank));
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

    /** The optional "Arma 3 Name" users set in Authentik; used for squad.xml only, never for the website */
    private static @Nullable String arma3Name(UserDto user) {
        var attributes = user.attributes();
        if (attributes != null && attributes.get("ttt") instanceof Map<?, ?> ttt && ttt.get("arma3name") instanceof String name && !name.isBlank()) {
            return name.strip();
        }
        return null;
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
