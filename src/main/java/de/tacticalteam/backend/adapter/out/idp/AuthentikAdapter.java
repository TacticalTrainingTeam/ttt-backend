package de.tacticalteam.backend.adapter.out.idp;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import de.tacticalteam.backend.adapter.out.idp.authentik.api.CoreApi;
import de.tacticalteam.backend.adapter.out.idp.authentik.api.SourcesApi;
import de.tacticalteam.backend.adapter.out.idp.authentik.model.UserDto;
import de.tacticalteam.backend.adapter.out.idp.authentik.model.UserSourceConnectionDto;
import de.tacticalteam.backend.domain.model.user.User;
import de.tacticalteam.backend.domain.port.out.IdpPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthentikAdapter implements IdpPort {

    private static final String STEAM_SOURCE_SLUG = "steam";
    private static final Pattern STEAM_OPEN_ID = Pattern.compile("^https://steamcommunity\\.com/openid/id/([0-9]+)$");

    private final CoreApi coreApi;
    private final SourcesApi sourcesApi;
    private final AuthentikMapper mapper;

    @Override
    public @NonNull Map<User, List<UUID>> fetchUsersAndRoleIds() {
        var userPksAndUserDto = fetchUsersInternal();
        var userUuidsAndSteamIds = fetchSteamIds(userPksAndUserDto);

        return userPksAndUserDto.values()
            .stream()
            .map(userDto -> {
                var user = mapper.toDomain(userDto, userUuidsAndSteamIds.get(userDto.getUuid()));
                var roleIds = Optional.ofNullable(userDto.getRoles())
                    .orElse(List.of());
                return Map.entry(user, roleIds);
            })
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private Map<Integer, UserDto> fetchUsersInternal() {
        var users = new HashMap<Integer, UserDto>();
        var page = BigDecimal.ONE;
        do {
            var response = coreApi.coreUsersList(null,
                null,
                null,
                null,
                null,
                null,
                null,
                true,
                false,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                page.intValue(),
                null,
                "users/ttt",
                null,
                null,
                null,
                null,
                null,
                null,
                null);

            Objects.requireNonNull(response.getBody());

            var body = response.getBody();
            page = body.getPagination()
                .getNext();
            body.getResults()
                .forEach(user -> users.put(user.getPk(), user));
        } while (!page.equals(BigDecimal.ZERO));
        return users;
    }

    private Map<UUID, String> fetchSteamIds(Map<Integer, UserDto> users) {
        var userConnections = new ArrayList<UserSourceConnectionDto>();
        var page = BigDecimal.ONE;
        do {
            log.debug("Fetching page {} of UserSourceConnections", page);
            var userConnectionsPage = sourcesApi.sourcesUserConnectionsAllList(null, page.intValue(), null, null, STEAM_SOURCE_SLUG, null);
            log.debug("Fetched page {} of UserSourceConnections, UserSourceConnections object: {}", page, userConnectionsPage);
            Objects.requireNonNull(userConnectionsPage.getBody());
            page = userConnectionsPage.getBody()
                .getPagination()
                .getNext();
            userConnections.addAll(userConnectionsPage.getBody()
                .getResults());
        } while (!page.equals(BigDecimal.ZERO));

        var userUuidAndSteamId = new HashMap<UUID, String>();
        for (var userConnection : userConnections) {
            var steamOpenId = userConnection.getIdentifier();
            var matcher = STEAM_OPEN_ID.matcher(steamOpenId);
            if (matcher.matches()) {
                var steamId = matcher.group(1);
                var userId = users.get(userConnection.getUser())
                    .getUuid();
                userUuidAndSteamId.put(userId, steamId);
            }
        }
        return userUuidAndSteamId;
    }
}
