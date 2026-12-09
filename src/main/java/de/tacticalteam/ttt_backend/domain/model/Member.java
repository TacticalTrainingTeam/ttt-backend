package de.tacticalteam.ttt_backend.domain.model;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

public record Member(
    UUID id,
    String name,
    Rank rank,
    @Nullable String avatar,
    @Nullable LocalDate memberSince,
    List<Medal> medals,
    List<CampaignRibbon> campaignRibbons,
    List<Abteilung> abteilungen) {
}
