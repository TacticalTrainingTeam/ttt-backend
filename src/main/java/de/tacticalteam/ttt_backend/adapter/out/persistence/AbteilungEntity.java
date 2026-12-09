package de.tacticalteam.ttt_backend.adapter.out.persistence;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "abteilungen")
@Getter
class AbteilungEntity {

    @Id
    private UUID id;
    private String name;
    private String icon;
    private String description;
    private UUID authentikGroupId;
}
