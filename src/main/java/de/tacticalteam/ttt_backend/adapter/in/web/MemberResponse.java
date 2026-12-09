package de.tacticalteam.ttt_backend.adapter.in.web;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

record MemberResponse(List<MemberDto> members, int total, @Nullable Instant lastUpdated) {

    record MemberDto(
        UUID id,
        String name,
        String rank,
        String avatar,
        @Nullable LocalDate memberSince,
        List<MedalDto> medals,
        List<CampaignRibbonDto> campaignRibbons,
        List<AbteilungDto> abteilungen) {
    }

    record MedalDto(UUID id, String name, String image, String description, boolean isRibbon) {
    }

    record CampaignRibbonDto(UUID id, String name, String image, String campaign, @Nullable String quarter, String year) {
    }

    record AbteilungDto(UUID id, String name, String icon, String description) {
    }
}
