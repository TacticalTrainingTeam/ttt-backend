package de.tacticalteam.ttt_backend.adapter.out.persistence;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import de.tacticalteam.ttt_backend.domain.model.Abteilung;
import de.tacticalteam.ttt_backend.domain.model.CampaignRibbon;
import de.tacticalteam.ttt_backend.domain.model.DirectoryMember;
import de.tacticalteam.ttt_backend.domain.model.Medal;
import de.tacticalteam.ttt_backend.domain.model.Member;
import de.tacticalteam.ttt_backend.domain.model.Roster;
import de.tacticalteam.ttt_backend.domain.port.out.MemberStoreOutPort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class MemberPersistenceAdapter implements MemberStoreOutPort {

    private static final Comparator<Member> ROSTER_ORDER = Comparator.comparing(Member::rank)
        .thenComparing(Member::name, String.CASE_INSENSITIVE_ORDER);
    private static final Comparator<Medal> MEDAL_ORDER = Comparator.comparing(Medal::name, String.CASE_INSENSITIVE_ORDER);
    private static final Comparator<CampaignRibbon> RIBBON_ORDER = Comparator.comparingInt(CampaignRibbon::year)
        .reversed()
        .thenComparing(CampaignRibbon::quarter, Comparator.nullsLast(Comparator.reverseOrder()))
        .thenComparing(CampaignRibbon::campaign, String.CASE_INSENSITIVE_ORDER);
    private static final Comparator<Abteilung> ABTEILUNG_ORDER = Comparator.comparing(Abteilung::name, String.CASE_INSENSITIVE_ORDER);

    private final MemberRepository memberRepository;
    private final AbteilungRepository abteilungRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Roster loadRoster() {
        var members = memberRepository.findByActiveTrue()
            .stream()
            .map(MemberPersistenceAdapter::toDomain)
            .sorted(ROSTER_ORDER)
            .toList();
        return new Roster(members, memberRepository.findLastSyncedAt());
    }

    @Override
    @Transactional
    public void synchronize(List<DirectoryMember> directoryMembers) {
        var now = Instant.now(clock);
        var existing = memberRepository.findAll()
            .stream()
            .collect(Collectors.toMap(MemberEntity::getAuthentikId, Function.identity()));
        var abteilungenByGroup = abteilungRepository.findAll()
            .stream()
            .collect(Collectors.toMap(AbteilungEntity::getAuthentikGroupId, Function.identity()));
        var synced = new HashSet<String>();

        for (var directoryMember : directoryMembers) {
            var entity = existing.computeIfAbsent(directoryMember.externalId(), id -> {
                var created = new MemberEntity();
                created.setAuthentikId(id);
                return created;
            });
            entity.setName(directoryMember.name());
            entity.setRank(directoryMember.rank());
            entity.setAvatar(directoryMember.avatar());
            entity.setMemberSince(directoryMember.memberSince());
            entity.setActive(true);
            entity.setLastSyncedAt(now);
            var abteilungen = directoryMember.groupIds()
                .stream()
                .map(abteilungenByGroup::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
            entity.getAbteilungen().retainAll(abteilungen);
            entity.getAbteilungen().addAll(abteilungen);
            synced.add(directoryMember.externalId());
        }

        existing.values()
            .stream()
            .filter(entity -> !synced.contains(entity.getAuthentikId()))
            .forEach(entity -> entity.setActive(false));

        memberRepository.saveAll(existing.values());
    }

    private static Member toDomain(MemberEntity entity) {
        return new Member(
            entity.getId(),
            entity.getName(),
            entity.getRank(),
            entity.getAvatar(),
            entity.getMemberSince(),
            entity.getMedals()
                .stream()
                .map(m -> new Medal(m.getId(), m.getName(), m.getImage(), m.getDescription(), m.isRibbon()))
                .sorted(MEDAL_ORDER)
                .toList(),
            entity.getCampaignRibbons()
                .stream()
                .map(r -> new CampaignRibbon(r.getId(), r.getName(), r.getImage(), r.getCampaign(), r.getQuarter(), r.getCampaignYear()))
                .sorted(RIBBON_ORDER)
                .toList(),
            entity.getAbteilungen()
                .stream()
                .map(a -> new Abteilung(a.getId(), a.getName(), a.getIcon(), a.getDescription()))
                .sorted(ABTEILUNG_ORDER)
                .toList());
    }
}
