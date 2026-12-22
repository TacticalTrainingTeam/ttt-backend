package de.tacticalteam.backend.adapter.out.persistence.jpa.mapping;

import org.mapstruct.Mapper;
import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.BadgeEntity;
import de.tacticalteam.backend.domain.model.badge.Badge;

@Mapper
public interface BadgeJpaMapper {

    BadgeEntity toEntity(Badge badge);

    Badge toDomain(BadgeEntity badgeEntity);
}
