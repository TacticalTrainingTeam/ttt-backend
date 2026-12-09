package de.tacticalteam.ttt_backend.configuration;

import java.time.ZoneId;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ttt.slotbot")
public record SlotbotProperties(String baseUrl, String apiToken, String userAgent, String eventUrlTemplate, ZoneId zoneId) {
}
