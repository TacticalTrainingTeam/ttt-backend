package de.tacticalteam.ttt_backend.domain.model;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

public record CampaignRibbon(UUID id, String name, String image, String campaign, @Nullable String quarter, int year) {
}
