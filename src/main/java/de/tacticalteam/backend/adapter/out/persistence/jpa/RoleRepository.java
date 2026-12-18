package de.tacticalteam.backend.adapter.out.persistence.jpa;

import java.util.UUID;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.RoleEntity;

public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
        INSERT INTO roles (id, code, type, name)
        VALUES (:id, :code, :type, :name)
        ON CONFLICT (id) DO UPDATE
        SET code = EXCLUDED.code, type = EXCLUDED.type, name = EXCLUDED.name
        """, nativeQuery = true)
    void upsertFromIdp(@Param("id") UUID id,
                       @Param("code") String code,
                       @Param("type") String type,
                       @Param("name") String name);
}
