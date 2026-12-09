package de.tacticalteam.ttt_backend.adapter.out.persistence;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "campaign_ribbons")
@Getter
class CampaignRibbonEntity {

    @Id
    private UUID id;
    private String name;
    private String campaign;
    private @Nullable String quarter;
    private int campaignYear;
    private String image;
}
