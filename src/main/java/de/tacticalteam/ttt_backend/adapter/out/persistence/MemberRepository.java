package de.tacticalteam.ttt_backend.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface MemberRepository extends JpaRepository<MemberEntity, UUID> {

    List<MemberEntity> findByActiveTrue();

    @Query("select max(m.lastSyncedAt) from MemberEntity m")
    @Nullable
    Instant findLastSyncedAt();
}
