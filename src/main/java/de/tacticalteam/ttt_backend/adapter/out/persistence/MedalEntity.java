package de.tacticalteam.ttt_backend.adapter.out.persistence;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "medals")
@Getter
class MedalEntity {

    @Id
    private UUID id;
    private String name;
    private String image;
    private String description;

    @Column(name = "is_ribbon")
    private boolean ribbon;

    private @Nullable UUID authentikGroupId;
}
