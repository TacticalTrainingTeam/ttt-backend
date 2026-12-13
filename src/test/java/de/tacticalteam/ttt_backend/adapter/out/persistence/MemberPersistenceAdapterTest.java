package de.tacticalteam.ttt_backend.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import de.tacticalteam.ttt_backend.domain.model.DirectoryMember;
import de.tacticalteam.ttt_backend.domain.model.Medal;
import de.tacticalteam.ttt_backend.domain.model.Member;
import de.tacticalteam.ttt_backend.domain.model.Rank;

@SpringBootTest
@ActiveProfiles({ "local", "test" })
@Transactional
class MemberPersistenceAdapterTest {

    @Autowired
    private MemberPersistenceAdapter adapter;

    @Test
    void synchronizeUpsertsMembersAndDeactivatesMissingOnes() {
        adapter.synchronize(List.of(
            new DirectoryMember("local-1", "Alpha Neu", Rank.OFFIZIER, "https://cdn.discordapp.com/avatars/1/a.png", LocalDate.of(2014, 3, 1), Set.of()),
            new DirectoryMember("new-1", "Echo", Rank.REKRUT, null, LocalDate.of(2026, 1, 1), Set.of(UUID.fromString("aaaaaaaa-0000-4000-8000-000000000001"), UUID.fromString("017f5abb-d5d2-4fc3-9412-35d832069bf0")))));

        var members = adapter.loadRoster().members();

        assertThat(members).extracting(Member::name).containsExactly("Alpha Neu", "Echo");
        assertThat(members.getFirst().avatar()).isEqualTo("https://cdn.discordapp.com/avatars/1/a.png");
        assertThat(members.getFirst().medals()).hasSize(2);
        assertThat(members.get(1).abteilungen()).extracting(a -> a.name()).containsExactly("Missionsbau", "Technik");
    }

    @Test
    void synchronizeReplacesAbteilungenOfExistingMembers() {
        adapter.synchronize(List.of(
            new DirectoryMember("local-3", "Charlie", Rank.UNTEROFFIZIER, null, LocalDate.of(2018, 11, 20), Set.of(UUID.fromString("017f5abb-d5d2-4fc3-9412-35d832069bf0")))));

        var charlie = adapter.loadRoster().members().getFirst();

        assertThat(charlie.abteilungen()).extracting(a -> a.name()).containsExactly("Technik");
    }

    @Test
    void synchronizeAssignsGroupMedalsAndKeepsManualOnes() {
        var medalOfHonor = UUID.fromString("ac29af9a-7d78-4040-aa37-a59f9b97d397");

        adapter.synchronize(List.of(new DirectoryMember("local-1", "Alpha", Rank.OFFIZIER, null, null, Set.of(medalOfHonor))));

        assertThat(adapter.loadRoster().members().getFirst().medals())
            .extracting(Medal::name)
            .containsExactly("Ehrenmedaille", "Medal of Honor", "Trainingsband Gold");

        adapter.synchronize(List.of(new DirectoryMember("local-1", "Alpha", Rank.OFFIZIER, null, null, Set.of())));

        assertThat(adapter.loadRoster().members().getFirst().medals())
            .extracting(Medal::name)
            .containsExactly("Ehrenmedaille", "Trainingsband Gold");
    }
}
