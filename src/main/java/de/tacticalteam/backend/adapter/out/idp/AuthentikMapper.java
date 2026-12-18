package de.tacticalteam.backend.adapter.out.idp;

import java.util.Map;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import de.tacticalteam.backend.adapter.out.idp.authentik.model.UserDto;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper
public interface AuthentikMapper {

    @Mapping(target = "id", source = "userDto.uuid")
    @Mapping(target = "name", source = "userDto.name")
    @Mapping(target = "avatarUrl", source = "userDto.avatar", conditionExpression = "java(userDto.getAvatar().startsWith(\"https://\"))")
    @Mapping(target = "steamId", source = "steamId")
    @Mapping(target = "arma3Name", source = "userDto", qualifiedByName = "mapArma3Name")
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "withRoles", ignore = true)
    @Mapping(target = "badges", ignore = true)
    @Mapping(target = "memberSince", ignore = true)
    User toDomain(UserDto userDto, String steamId);

    @Named("mapArma3Name")
    default String mapArma3Name(UserDto userDto) {
        return Optional.ofNullable(userDto.getAttributes())
            .map(attr -> attr.get("ttt"))
            .map(attr -> attr instanceof Map<?, ?> map ? map.get("arma3name") : null)
            .map(Object::toString)
            .filter(s -> !s.isBlank())
            .orElse(null);
    }

}
