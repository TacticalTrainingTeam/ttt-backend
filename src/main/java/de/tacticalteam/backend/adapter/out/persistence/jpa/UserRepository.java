package de.tacticalteam.backend.adapter.out.persistence.jpa;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import de.tacticalteam.backend.adapter.out.persistence.jpa.entities.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    List<UserEntity> findAllByRolesNotEmpty();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
        INSERT INTO users (id, name, avatar_url, steam_id, arma3_name, member_since)
        VALUES (:id, :name, :avatarUrl, :steamId, :arma3Name, :memberSince)
        ON CONFLICT (id) DO UPDATE
        SET name = EXCLUDED.name,
            avatar_url = EXCLUDED.avatar_url,
            steam_id = EXCLUDED.steam_id,
            arma3_name = EXCLUDED.arma3_name,
            member_since = EXCLUDED.member_since
        """, nativeQuery = true)
    void upsertPartialUser(@Param("id") UUID id,
        @Param("name") String name,
        @Param("avatarUrl") String avatarUrl,
        @Param("steamId") String steamId,
        @Param("arma3Name") String arma3Name,
        @Param("memberSince") LocalDate memberSince);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "DELETE FROM user_roles WHERE user_id = :userId", nativeQuery = true)
    void deleteRolesOfUser(@Param("userId") UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
        INSERT INTO user_roles (user_id, role_id)
        SELECT :userId, r.id FROM roles r WHERE r.id IN (:roleIds)
        """, nativeQuery = true)
    void insertUserRoles(@Param("userId") UUID userId, @Param("roleIds") Collection<UUID> roleIds);
}
