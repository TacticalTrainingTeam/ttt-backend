package de.tacticalteam.backend.adapter.out.persistence.jpa;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {
}
