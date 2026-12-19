package de.tacticalteam.backend.adapter.in.web.users;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import de.tacticalteam.backend.adapter.in.web.RoleDto;
import de.tacticalteam.backend.adapter.in.web.UserDto;
import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper
public interface UsersMapper {

    // This is necessary because MapStruct doesn't recognize the rank() method in the record because it's a custom method and not a record attribute
    @Mapping(target = "rank", expression = "java(toDto(user.rank()))")
    @Mapping(target = "isMember", expression = "java(user.isMember())")
    UserDto toDto(User user);

    List<UserDto> toDto(List<User> users);

    @Mapping(target = "weight", expression = "java(role.weight())")
    RoleDto toDto(Role role);
}
