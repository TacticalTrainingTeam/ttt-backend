package de.tacticalteam.backend.adapter.out.persistence.jpa.mapping;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.UserEntity;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper(uses = {BadgeMapper.class, RoleMapper.class})
public interface UserMapper {

    UserEntity toEntity(User user);

    @Mapping(target = "withRoles", ignore = true)
    User toDomain(UserEntity userEntity);

    List<User> toDomain(List<UserEntity> userEntities);

    List<UserEntity> toEntity(List<User> users);
}
