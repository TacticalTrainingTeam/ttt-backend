package de.tacticalteam.ttt_backend.domain.service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import de.tacticalteam.ttt_backend.domain.model.Rank;
import de.tacticalteam.ttt_backend.domain.model.SquadMember;
import de.tacticalteam.ttt_backend.domain.port.in.SquadInPort;
import de.tacticalteam.ttt_backend.domain.port.out.SquadDirectoryOutPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SquadService implements SquadInPort {

    public static final String SQUAD_CACHE = "squad";

    private static final Set<Rank> SQUAD_RANKS = EnumSet.of(Rank.OFFIZIER, Rank.UNTEROFFIZIER, Rank.VETERAN, Rank.SOLDAT);

    /** Empty while the Authentik sync is off, e.g. in the local profile */
    private final ObjectProvider<SquadDirectoryOutPort> squadDirectory;

    @Override
    @Cacheable(SQUAD_CACHE)
    public List<SquadMember> getSquadMembers() {
        return squadDirectory.stream()
            .flatMap(directory -> directory.fetchSquadMembers().stream())
            .filter(member -> SQUAD_RANKS.contains(member.rank()))
            .toList();
    }
}
