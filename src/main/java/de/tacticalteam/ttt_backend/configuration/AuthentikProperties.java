package de.tacticalteam.ttt_backend.configuration;

import java.util.Map;
import java.util.UUID;

import org.springframework.boot.context.properties.ConfigurationProperties;

import de.tacticalteam.ttt_backend.domain.model.Rank;

@ConfigurationProperties("ttt.authentik")
public record AuthentikProperties(String baseUrl, String apiToken, Map<Rank, UUID> rankGroups) {

    public AuthentikProperties {
        rankGroups = rankGroups == null ? Map.of() : Map.copyOf(rankGroups);
    }
}
