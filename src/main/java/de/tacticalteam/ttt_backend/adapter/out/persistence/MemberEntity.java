package de.tacticalteam.ttt_backend.adapter.out.persistence;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import de.tacticalteam.ttt_backend.domain.model.Rank;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "members")
@Getter
@Setter
class MemberEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String authentikId;
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "member_rank")
    private Rank rank;

    private @Nullable String avatar;
    private @Nullable LocalDate memberSince;
    private boolean active;
    private @Nullable Instant lastSyncedAt;

    @ManyToMany
    @JoinTable(name = "member_medals", joinColumns = @JoinColumn(name = "member_id"), inverseJoinColumns = @JoinColumn(name = "medal_id"))
    private Set<MedalEntity> medals = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "member_campaign_ribbons", joinColumns = @JoinColumn(name = "member_id"), inverseJoinColumns = @JoinColumn(name = "campaign_ribbon_id"))
    private Set<CampaignRibbonEntity> campaignRibbons = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "member_abteilungen", joinColumns = @JoinColumn(name = "member_id"), inverseJoinColumns = @JoinColumn(name = "abteilung_id"))
    private Set<AbteilungEntity> abteilungen = new HashSet<>();
}
