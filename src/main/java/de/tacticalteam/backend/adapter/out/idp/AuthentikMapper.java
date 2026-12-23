package de.tacticalteam.backend.adapter.out.idp;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import de.tacticalteam.backend.adapter.out.idp.authentik.model.UserDto;
import de.tacticalteam.backend.domain.model.user.User;
import lombok.extern.slf4j.Slf4j;

@Mapper
@Slf4j
abstract class AuthentikMapper {

    private static final String TTT_PREFIX_REGEX = "^\\[TTT]";

    @Mapping(target = "id", source = "userDto.uuid")
    @Mapping(target = "name", source = "userDto.name", qualifiedByName = "mapName")
    @Mapping(target = "avatarUrl", source = "userDto.avatar", conditionExpression = "java(userDto.avatar() != null && userDto.avatar().startsWith(\"https://\"))")
    @Mapping(target = "steamId", source = "steamId")
    @Mapping(target = "arma3Name", source = "userDto", qualifiedByName = "mapArma3Name")
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "badges", ignore = true)
    @Mapping(target = "memberSince", source = "userDto", qualifiedByName = "mapMemberSince")
    abstract User toDomain(UserDto userDto, String steamId);


    @Named("mapName")
    String mapName(String name) {
        return Optional.ofNullable(name)
            .map(s -> s.replaceFirst(TTT_PREFIX_REGEX, "")
                .trim())
            .orElseThrow();
    }

    @Named("mapArma3Name")
    String mapArma3Name(UserDto userDto) {
        return tttAttribute(userDto, "arma3name")
            .map(s -> s.replaceFirst(TTT_PREFIX_REGEX, "")
                .trim())
            .orElse(null);
    }

    @Named("mapMemberSince")
    LocalDate mapMemberSince(UserDto userDto) {
        try {
            return tttAttribute(userDto, "memberSince")
                .map(s -> LocalDate.parse(s.trim()))
                .orElse(null);
        } catch (DateTimeParseException _) {
            // A typo must not abort the synchronization of all users
            log.warn("Ignoring invalid memberSince of user {}", userDto.uuid());
            return null;
        }
    }

    private static Optional<String> tttAttribute(UserDto userDto, String key) {
        return Optional.ofNullable(userDto.attributes())
            .map(attr -> attr.get("ttt"))
            .map(attr -> attr instanceof Map<?, ?> map ? map.get(key) : null)
            .map(Object::toString)
            .filter(s -> !s.isBlank());
    }

}
