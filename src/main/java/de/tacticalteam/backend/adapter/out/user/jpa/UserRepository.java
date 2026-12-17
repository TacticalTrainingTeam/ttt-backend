package de.tacticalteam.backend.adapter.out.user.jpa;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import de.tacticalteam.backend.adapter.out.user.jpa.entities.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {
}
