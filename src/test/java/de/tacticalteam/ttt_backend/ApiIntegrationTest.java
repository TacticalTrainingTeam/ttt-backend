package de.tacticalteam.ttt_backend;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClientException;

import de.tacticalteam.ttt_backend.domain.model.Event;
import de.tacticalteam.ttt_backend.domain.port.out.EventOutPort;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({ "local", "test" })
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventOutPort eventOutPort;

    @Test
    void membersReturnsActiveMembersOrderedByRank() throws Exception {
        mockMvc.perform(get("/api/v1/members"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(3))
            .andExpect(jsonPath("$.lastUpdated").value("2026-01-01T12:00:00Z"))
            .andExpect(jsonPath("$.members[0].name").value("Alpha"))
            .andExpect(jsonPath("$.members[0].rank").value("offizier"))
            .andExpect(jsonPath("$.members[0].avatar").value(""))
            .andExpect(jsonPath("$.members[0].memberSince").value("2014-03-01"))
            .andExpect(jsonPath("$.members[0].medals[0].name").value("Ehrenmedaille"))
            .andExpect(jsonPath("$.members[0].medals[0].isRibbon").value(false))
            .andExpect(jsonPath("$.members[0].medals[1].isRibbon").value(true))
            .andExpect(jsonPath("$.members[0].campaignRibbons[0].name").value("Paradiso Kampagne"))
            .andExpect(jsonPath("$.members[0].campaignRibbons[0].quarter").value("Q4"))
            .andExpect(jsonPath("$.members[0].campaignRibbons[0].year").value("2013"))
            .andExpect(jsonPath("$.members[1].name").value("Charlie"))
            .andExpect(jsonPath("$.members[1].abteilungen[0].name").value("Missionsbau"))
            .andExpect(jsonPath("$.members[2].name").value("Bravo"));
    }

    @Test
    void statsCountsActiveMembersPerRank() throws Exception {
        mockMvc.perform(get("/api/v1/members/stats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.stats.offizier").value(1))
            .andExpect(jsonPath("$.stats.unteroffizier").value(1))
            .andExpect(jsonPath("$.stats.soldat").value(1))
            .andExpect(jsonPath("$.stats.gast").value(0))
            .andExpect(jsonPath("$.totalMembers").value(3));
    }

    @Test
    void upcomingEventsMapsSlotbotEvents() throws Exception {
        var start = ZonedDateTime.now(ZoneId.of("Europe/Berlin")).plusDays(1).withHour(19).withMinute(30).withSecond(0).withNano(0);
        given(eventOutPort.fetchEvents(any(), any()))
            .willReturn(List.of(new Event(42, "Operation Test", start, 3, "Coop", "https://events.example/events/42")));

        mockMvc.perform(get("/api/v1/events/upcoming").param("limit", "3"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.events[0].id").value("42"))
            .andExpect(jsonPath("$.events[0].title").value("Operation Test"))
            .andExpect(jsonPath("$.events[0].date").value(start.toLocalDate().toString()))
            .andExpect(jsonPath("$.events[0].startTime").value("19:30"))
            .andExpect(jsonPath("$.events[0].durationHours").value(3))
            .andExpect(jsonPath("$.events[0].type").value("Coop"))
            .andExpect(jsonPath("$.events[0].eventUrl").value("https://events.example/events/42"));
    }

    @Test
    void upcomingEventsRejectsInvalidLimit() throws Exception {
        mockMvc.perform(get("/api/v1/events/upcoming").param("limit", "500"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void upcomingEventsReturnsBadGatewayWhenSlotbotFails() throws Exception {
        given(eventOutPort.fetchEvents(any(), any())).willThrow(new RestClientException("boom"));

        mockMvc.perform(get("/api/v1/events/upcoming"))
            .andExpect(status().isBadGateway())
            .andExpect(jsonPath("$.detail").value("Upstream service unavailable"));
    }

    @Test
    void everythingElseIsDenied() throws Exception {
        mockMvc.perform(post("/api/v1/members"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/actuator/env"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/unknown"))
            .andExpect(status().isForbidden());
    }

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk());
    }
}
