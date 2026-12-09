package de.tacticalteam.ttt_backend.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class RosterTest {

    @Test
    void countByRankListsEveryRankInOrder() {
        var roster = new Roster(List.of(member(Rank.SOLDAT), member(Rank.SOLDAT), member(Rank.OFFIZIER)), null);

        assertThat(roster.countByRank()).containsExactly(
            entry(Rank.OFFIZIER, 1L),
            entry(Rank.UNTEROFFIZIER, 0L),
            entry(Rank.VETERAN, 0L),
            entry(Rank.SOLDAT, 2L),
            entry(Rank.REKRUT, 0L),
            entry(Rank.GAST, 0L));
    }

    private static Member member(Rank rank) {
        return new Member(UUID.randomUUID(), rank.name(), rank, null, null, List.of(), List.of(), List.of());
    }
}
