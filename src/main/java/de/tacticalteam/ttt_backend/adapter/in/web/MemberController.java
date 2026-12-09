package de.tacticalteam.ttt_backend.adapter.in.web;

import java.util.LinkedHashMap;
import java.util.Locale;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import de.tacticalteam.ttt_backend.adapter.in.web.MemberResponse.AbteilungDto;
import de.tacticalteam.ttt_backend.adapter.in.web.MemberResponse.CampaignRibbonDto;
import de.tacticalteam.ttt_backend.adapter.in.web.MemberResponse.MedalDto;
import de.tacticalteam.ttt_backend.adapter.in.web.MemberResponse.MemberDto;
import de.tacticalteam.ttt_backend.domain.model.Member;
import de.tacticalteam.ttt_backend.domain.model.Rank;
import de.tacticalteam.ttt_backend.domain.port.in.MemberInPort;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
class MemberController {

    private final MemberInPort memberInPort;

    @GetMapping
    MemberResponse members() {
        var roster = memberInPort.getRoster();
        var members = roster.members()
            .stream()
            .map(MemberController::toDto)
            .toList();
        return new MemberResponse(members, members.size(), roster.lastUpdated());
    }

    @GetMapping("/stats")
    MemberStatsResponse stats() {
        var roster = memberInPort.getRoster();
        var stats = new LinkedHashMap<String, Long>();
        roster.countByRank().forEach((rank, count) -> stats.put(rankKey(rank), count));
        var total = roster.members().size();
        return new MemberStatsResponse(stats, total, total);
    }

    private static String rankKey(Rank rank) {
        return rank.name().toLowerCase(Locale.ROOT);
    }

    private static String avatarOrEmpty(Member member) {
        var avatar = member.avatar();
        return avatar == null ? "" : avatar;
    }

    private static MemberDto toDto(Member member) {
        return new MemberDto(
            member.id(),
            member.name(),
            rankKey(member.rank()),
            avatarOrEmpty(member),
            member.memberSince(),
            member.medals().stream().map(m -> new MedalDto(m.id(), m.name(), m.image(), m.description(), m.ribbon())).toList(),
            member.campaignRibbons().stream().map(r -> new CampaignRibbonDto(r.id(), r.name(), r.image(), r.campaign(), r.quarter(), String.valueOf(r.year()))).toList(),
            member.abteilungen().stream().map(a -> new AbteilungDto(a.id(), a.name(), a.icon(), a.description())).toList());
    }
}
