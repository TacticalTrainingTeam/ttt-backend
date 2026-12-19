package de.tacticalteam.backend.adapter.out.persistence.jpa.mapping;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.RoleEntity;
import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.model.role.RoleCode;
import de.tacticalteam.backend.domain.model.role.RoleType;

@Mapper
public interface RoleMapper {

    RoleEntity toEntity(Role role);

    Role toDomain(RoleEntity roleEntity);

    List<RoleEntity> toEntity(List<Role> roles);

    List<Role> toDomain(List<RoleEntity> roleEntities);

}
