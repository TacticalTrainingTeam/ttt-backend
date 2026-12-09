package de.tacticalteam.ttt_backend.domain.model;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

public record Roster(List<Member> members, @Nullable Instant lastUpdated) {

    public Map<Rank, Long> countByRank() {
        var counts = new EnumMap<Rank, Long>(Rank.class);
        for (var rank : Rank.values()) {
            counts.put(rank, 0L);
        }
        members.forEach(member -> counts.merge(member.rank(), 1L, Long::sum));
        return counts;
    }
}
