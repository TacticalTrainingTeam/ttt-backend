package de.tacticalteam.backend.adapter.out.user.jpa.mapping;

import org.mapstruct.Mapper;

import de.tacticalteam.backend.adapter.out.user.jpa.entities.UserEntity;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper(uses = {BadgeMapper.class, RoleMapper.class})
public interface UserMapper {

    UserEntity toEntity(User user);

    User toDomain(UserEntity userEntity);
}
