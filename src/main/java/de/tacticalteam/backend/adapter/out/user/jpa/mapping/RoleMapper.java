package de.tacticalteam.backend.adapter.out.user.jpa.mapping;

import org.mapstruct.Mapper;

import de.tacticalteam.backend.adapter.out.user.jpa.entities.RoleEntity;
import de.tacticalteam.backend.domain.model.user.Role;

@Mapper
public interface RoleMapper {

    RoleEntity toEntity(Role role);

    Role toDomain(RoleEntity roleEntity);
}
