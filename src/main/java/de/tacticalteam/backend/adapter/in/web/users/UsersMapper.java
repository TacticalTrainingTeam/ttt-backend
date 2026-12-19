package de.tacticalteam.backend.adapter.in.web.users;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import de.tacticalteam.backend.adapter.in.web.BadgeDto;
import de.tacticalteam.backend.adapter.in.web.RoleDto;
import de.tacticalteam.backend.adapter.in.web.UserDto;
import de.tacticalteam.backend.domain.model.badge.Badge;
import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper
public interface UsersMapper {

    // This is necessary because MapStruct doesn't recognize the rank() method in the record because it's a custom method and not a record attribute
    @Mapping(target = "rank", expression = "java(toDto(user.rank()))")
    @Mapping(target = "isMember", expression = "java(user.isMember())")
    UserDto toDto(User user);

    List<UserDto> toDto(List<User> users);

    @Mapping(target = "imageReference", source = "imageReference", qualifiedByName = "toAbsoluteUrl")
    BadgeDto toDto(Badge badge);

    @Mapping(target = "weight", expression = "java(role.weight())")
    RoleDto toDto(Role role);

    @Named("toAbsoluteUrl")
    default String toAbsoluteUrl(String reference) {
        if (reference.startsWith("http://") || reference.startsWith("https://")) {
            return reference;
        }

        try {
            return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(reference)
                .toUriString();
        } catch (IllegalStateException exception) {
            return reference;
        }
    }
}
