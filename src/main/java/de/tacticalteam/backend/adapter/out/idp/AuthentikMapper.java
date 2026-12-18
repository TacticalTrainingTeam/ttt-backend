package de.tacticalteam.backend.adapter.out.idp;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.tuple.Pair;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import de.tacticalteam.backend.adapter.out.idp.authentik.model.GroupDto;
import de.tacticalteam.backend.adapter.out.idp.authentik.model.UserDto;
import de.tacticalteam.backend.domain.model.user.Role;
import de.tacticalteam.backend.domain.model.user.RoleCode;
import de.tacticalteam.backend.domain.model.user.RoleType;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper
abstract class AuthentikMapper {

    private static final Map<UUID, Pair<RoleCode, RoleType>> ROLE_MAPPING = Map.of(UUID.fromString("967004f1-2420-43f8-90f1-51850e099d34"),
        Pair.of(RoleCode.ADMIN, RoleType.FUNCTION));

    private static final String TTT_PREFIX_REGEX = "^\\[TTT\\]";

    @Mapping(target = "id", source = "userDto.uuid")
    @Mapping(target = "name", source = "userDto.name", qualifiedByName = "mapName")
    @Mapping(target = "avatarUrl", source = "userDto.avatar", conditionExpression = "java(userDto.getAvatar().startsWith(\"https://\"))")
    @Mapping(target = "steamId", source = "steamId")
    @Mapping(target = "arma3Name", source = "userDto", qualifiedByName = "mapArma3Name")
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "withRoles", ignore = true)
    @Mapping(target = "badges", ignore = true)
    @Mapping(target = "memberSince", ignore = true)
    abstract User toDomain(UserDto userDto, String steamId);

    Role toDomain(GroupDto groupDto) {
        if (groupDto == null || !ROLE_MAPPING.containsKey(groupDto.getPk())) {
            return null;
        }
        var mappingInfo = ROLE_MAPPING.get(groupDto.getPk());
        return new Role(groupDto.getPk(), mappingInfo.getLeft(), mappingInfo.getRight(), groupDto.getName(), null, null);
    }

    List<Role> toDomain(List<GroupDto> groups) {
        return groups.stream()
            .map(this::toDomain)
            .filter(Objects::nonNull)
            .toList();
    }

    @Named("mapName")
    String mapName(String name) {
        return name.replaceFirst(TTT_PREFIX_REGEX, "")
            .trim();
    }

    @Named("mapArma3Name")
    String mapArma3Name(UserDto userDto) {
        return Optional.ofNullable(userDto.getAttributes())
            .map(attr -> attr.get("ttt"))
            .map(attr -> attr instanceof Map<?, ?> map ? map.get("arma3name") : null)
            .map(Object::toString)
            .filter(s -> !s.isBlank())
            .map(s -> s.replaceFirst(TTT_PREFIX_REGEX, "")
                .trim())
            .orElse(null);
    }

}
