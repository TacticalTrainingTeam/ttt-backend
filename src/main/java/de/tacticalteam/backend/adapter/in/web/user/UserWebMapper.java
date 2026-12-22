package de.tacticalteam.backend.adapter.in.web.user;

import java.net.URI;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import de.tacticalteam.backend.adapter.in.web.BadgeDto;
import de.tacticalteam.backend.adapter.in.web.RoleDto;
import de.tacticalteam.backend.adapter.in.web.UserDto;
import de.tacticalteam.backend.domain.model.badge.Badge;
import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper
public interface UserWebMapper {

    // This is necessary because MapStruct doesn't recognize the rank() method in the record because it's a custom method and not a record attribute
    @Mapping(target = "rank", expression = "java(toDto(user.rank()))")
    @Mapping(target = "isMember", expression = "java(user.isMember())")
    UserDto toDto(User user);

    List<UserDto> toDto(List<User> users);

    @Mapping(target = "imageUrl", source = "imageReference")
    BadgeDto toDto(Badge badge);

    @Mapping(target = "weight", expression = "java(role.weight())")
    RoleDto toDto(Role role);

    default URI toUrl(String reference) {
        if (reference == null) {
            return null;
        }
        try {
            if (reference.startsWith("http://") || reference.startsWith("https://")) {
                return URI.create(reference);
            }

            return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(reference)
                .build()
                .toUri();
        } catch (IllegalStateException exception) {
            LoggerFactory.getLogger(UserWebMapper.class)
                .error("Error creating URI from reference: {}", reference, exception);
            return null;
        }
    }
}
