package de.tacticalteam.backend.adapter.out.persistence.jpa.mapping;

import org.mapstruct.Mapper;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.BadgeEntity;
import de.tacticalteam.backend.domain.model.user.Badge;

@Mapper
public interface BadgeMapper {

    BadgeEntity toEntity(Badge badge);

    Badge toDomain(BadgeEntity badgeEntity);
}
