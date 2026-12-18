package de.tacticalteam.backend.adapter.out.persistence.jpa;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.RoleEntity;

public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {
}
