package de.tacticalteam.ttt_backend.domain.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import de.tacticalteam.ttt_backend.domain.model.Roster;
import de.tacticalteam.ttt_backend.domain.port.in.MemberInPort;
import de.tacticalteam.ttt_backend.domain.port.out.MemberStoreOutPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService implements MemberInPort {

    public static final String ROSTER_CACHE = "roster";

    private final MemberStoreOutPort memberStore;

    @Override
    @Cacheable(ROSTER_CACHE)
    public Roster getRoster() {
        return memberStore.loadRoster();
    }
}
