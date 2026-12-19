package de.tacticalteam.backend.adapter.out.idp;

import java.util.Map;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import de.tacticalteam.backend.adapter.out.idp.authentik.model.UserDto;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper
abstract class AuthentikMapper {

    private static final String TTT_PREFIX_REGEX = "^\\[TTT]";

    @Mapping(target = "id", source = "userDto.uuid")
    @Mapping(target = "name", source = "userDto.name", qualifiedByName = "mapName")
    @Mapping(target = "avatarUrl", source = "userDto.avatar", conditionExpression = "java(userDto.avatar() != null && userDto.avatar().startsWith(\"https://\"))")
    @Mapping(target = "steamId", source = "steamId")
    @Mapping(target = "arma3Name", source = "userDto", qualifiedByName = "mapArma3Name")
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "badges", ignore = true)
    @Mapping(target = "memberSince", ignore = true)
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
        return Optional.ofNullable(userDto.attributes())
            .map(attr -> attr.get("ttt"))
            .map(attr -> attr instanceof Map<?, ?> map ? map.get("arma3name") : null)
            .map(Object::toString)
            .filter(s -> !s.isBlank())
            .map(s -> s.replaceFirst(TTT_PREFIX_REGEX, "")
                .trim())
            .orElse(null);
    }

}
