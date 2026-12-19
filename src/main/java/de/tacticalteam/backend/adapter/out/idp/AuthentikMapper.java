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
import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.model.role.RoleCode;
import de.tacticalteam.backend.domain.model.role.RoleType;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper
abstract class AuthentikMapper {

    //@formatter:off
    private static final Map<UUID, Pair<RoleCode, RoleType>> ROLE_MAPPING = Map.ofEntries(
        Map.entry(UUID.fromString("15596018-e696-4b0a-9940-d2126ddaf100"), Pair.of(RoleCode.OFFIZIER, RoleType.RANK)),
        Map.entry(UUID.fromString("c57dac86-5452-4464-91f3-462a3cde9437"), Pair.of(RoleCode.UNTEROFFIZIER, RoleType.RANK)),
        Map.entry(UUID.fromString("27d9591f-e008-42d0-b571-f9e5b1febea0"), Pair.of(RoleCode.VETERAN, RoleType.RANK)),
        Map.entry(UUID.fromString("0f65053d-0389-4e73-a91c-bbf6083412e2"), Pair.of(RoleCode.SOLDAT, RoleType.RANK)),
        Map.entry(UUID.fromString("5e61c667-3b3b-4e17-83bc-d8030dbc56f6"), Pair.of(RoleCode.REKRUT, RoleType.RANK)),
        Map.entry(UUID.fromString("ee5e6494-7785-46a5-aa41-9f4bc7d9e48f"), Pair.of(RoleCode.GAST, RoleType.RANK)),
        Map.entry(UUID.fromString("e8f303e5-7216-4a86-9ca5-9d4bb24f0f38"), Pair.of(RoleCode.PARTNER, RoleType.RANK)),
        Map.entry(UUID.fromString("967004f1-2420-43f8-90f1-51850e099d34"), Pair.of(RoleCode.ADMIN, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("6b616b49-fbe6-4afd-a18d-c30de19178bf"), Pair.of(RoleCode.MISSIONSBAUER, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("54be2ae9-2561-4114-bfd5-66a9877c5daf"), Pair.of(RoleCode.STREAMER, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("01fb4195-eab6-415e-9348-4964f2d8d38a"), Pair.of(RoleCode.TECHNIK_CHECKER, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("1c3fb5f9-965f-44b6-895d-cf4216fbca1a"), Pair.of(RoleCode.TRAINER, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("acb2a4b8-de44-46a0-bcb5-e00ed82d5246"), Pair.of(RoleCode.OFFIZIER_E_SPORT, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("1e3ccdf1-bd3b-480f-b58b-a6ba3191fb96"), Pair.of(RoleCode.OFFIZIER_EVENTS, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("14665bb0-cce3-46cd-b79d-4deffbe2c3b2"), Pair.of(RoleCode.OFFIZIER_FINANZEN_UND_VERWALTUNG, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("32d92f52-c728-4f07-a5ee-2dbea1dce5c9"), Pair.of(RoleCode.OFFIZIER_MISSIONSBAU, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("36feffe0-dd97-4cc1-af49-f97ef1853f93"), Pair.of(RoleCode.OFFIZIER_PR, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("8e26c4d8-aee5-44ad-83cc-f47f04a5f4ba"), Pair.of(RoleCode.OFFIZIER_PERSONAL, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("0946efb0-a505-486f-8d4f-877a7fb6e94e"), Pair.of(RoleCode.OFFIZIER_QM, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("edcd45f2-6593-4e39-a1f3-9f3f906ce80b"), Pair.of(RoleCode.OFFIZIER_TECHNIK, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("36d69c4f-1570-4617-bf55-8f3944610b0a"), Pair.of(RoleCode.OFFIZIER_TRAININGS, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("32668576-c585-44bd-88c9-a452b567538e"), Pair.of(RoleCode.OFFIZIER_VERBINDUNG_EXTERN, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("42b41f8a-6ca9-4fbe-862a-f0e702c80342"), Pair.of(RoleCode.OFFIZIER_VERBINDUNG_INTERN, RoleType.FUNCTION)),
        Map.entry(UUID.fromString("7b140b8d-73eb-4dc9-a1f8-69463df7d0d8"), Pair.of(RoleCode.ABTEILUNG_E_SPORT, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("97ea9ac3-c32e-4edc-90e8-b4b71577a1cb"), Pair.of(RoleCode.ABTEILUNG_EVENTS, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("76683bcf-bf7a-4d2f-8cc0-aabc14f2b677"), Pair.of(RoleCode.ABTEILUNG_FINANZEN_UND_VERWALTUNG, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("6ae3ba46-cfd5-4d51-80f0-c4d762fe0688"), Pair.of(RoleCode.ABTEILUNG_MISSIONSBAU, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("e94af36a-b227-47a1-a58f-3a5bd108400e"), Pair.of(RoleCode.ABTEILUNG_PR, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("62c4d769-14d5-45f2-969b-ea9aef4f7982"), Pair.of(RoleCode.ABTEILUNG_PERSONAL, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("2cf9b205-ca05-4c46-bc98-fbd61535d676"), Pair.of(RoleCode.ABTEILUNG_QM, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("017f5abb-d5d2-4fc3-9412-35d832069bf0"), Pair.of(RoleCode.ABTEILUNG_TECHNIK, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("3e65b166-885f-4358-aaa1-e9b4205fcd8f"), Pair.of(RoleCode.ABTEILUNG_TRAININGS, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("41ef10b1-b343-4ebd-9a1a-a8e37ece688c"), Pair.of(RoleCode.ABTEILUNG_VERBINDUNG_EXTERN, RoleType.DEPARTMENT)),
        Map.entry(UUID.fromString("5c516915-8835-47c7-8cc3-73c97117277c"), Pair.of(RoleCode.ABTEILUNG_VERBINDUNG_INTERN, RoleType.DEPARTMENT))
    );
    //@formatter:on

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

    Role toDomain(GroupDto groupDto) {
        if (groupDto == null || !ROLE_MAPPING.containsKey(groupDto.pk())) {
            return null;
        }
        var mappingInfo = ROLE_MAPPING.get(groupDto.pk());
        return new Role(groupDto.pk(), mappingInfo.getLeft(), mappingInfo.getRight(), groupDto.name(), null, null);
    }

    List<Role> toDomain(List<GroupDto> groups) {
        return groups.stream()
            .map(this::toDomain)
            .filter(Objects::nonNull)
            .toList();
    }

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
