package de.tacticalteam.backend.adapter.out.persistence.jpa.mapping;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.BadgeEntity;
import de.tacticalteam.backend.domain.model.badge.Badge;
import de.tacticalteam.backend.domain.model.badge.BadgeType;

@Mapper
public interface BadgeMapper {

    BadgeEntity toEntity(Badge badge);

    Badge toDomain(BadgeEntity badgeEntity);

    @ValueMapping(target = "OTHER", source = MappingConstants.ANY_REMAINING)
    @ValueMapping(target = "OTHER", source = MappingConstants.NULL)
    BadgeType mapBadgeType(String type);
}
