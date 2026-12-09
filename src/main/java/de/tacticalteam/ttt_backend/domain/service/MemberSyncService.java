package de.tacticalteam.ttt_backend.domain.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import de.tacticalteam.ttt_backend.domain.port.out.MemberDirectoryOutPort;
import de.tacticalteam.ttt_backend.domain.port.out.MemberStoreOutPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBooleanProperty("ttt.member-sync.enabled")
public class MemberSyncService {

    private final MemberDirectoryOutPort memberDirectory;
    private final MemberStoreOutPort memberStore;

    @Scheduled(initialDelayString = "${ttt.member-sync.initial-delay}", fixedDelayString = "${ttt.member-sync.interval}")
    @CacheEvict(cacheNames = MemberService.ROSTER_CACHE, allEntries = true)
    public void synchronize() {
        try {
            var directoryMembers = memberDirectory.fetchMembers();
            if (directoryMembers.isEmpty()) {
                log.warn("Member directory returned no members, keeping current roster");
                return;
            }
            memberStore.synchronize(directoryMembers);
            log.info("Synchronized {} members", directoryMembers.size());
        } catch (RuntimeException e) {
            log.error("Member synchronization failed", e);
        }
    }
}
