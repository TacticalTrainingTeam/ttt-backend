package de.tacticalteam.backend.adapter.out.persistence.jpa.mapping;

import java.util.List;

import org.mapstruct.Mapper;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.RoleEntity;
import de.tacticalteam.backend.domain.model.user.Role;

@Mapper
public interface RoleMapper {

    RoleEntity toEntity(Role role);

    Role toDomain(RoleEntity roleEntity);

    List<RoleEntity> toEntity(List<Role> roles);

    List<Role> toDomain(List<RoleEntity> roleEntities);
}
