package de.tacticalteam.backend.adapter.out.persistence.jpa.mapping;

import java.util.List;

import org.mapstruct.Mapper;
import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.UserEntity;
import de.tacticalteam.backend.domain.model.user.User;

@Mapper(uses = {BadgeJpaMapper.class, RoleJpaMapper.class})
public interface UserJpaMapper {

    UserEntity toEntity(User user);

    User toDomain(UserEntity userEntity);

    List<User> toDomain(List<UserEntity> userEntities);

    List<UserEntity> toEntity(List<User> users);
}
