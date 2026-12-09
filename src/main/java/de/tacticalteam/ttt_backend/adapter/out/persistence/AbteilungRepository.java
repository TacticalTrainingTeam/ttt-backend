package de.tacticalteam.ttt_backend.adapter.out.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface AbteilungRepository extends JpaRepository<AbteilungEntity, UUID> {
}
