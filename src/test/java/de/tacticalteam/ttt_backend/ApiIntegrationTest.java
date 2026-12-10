package de.tacticalteam.ttt_backend;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import de.tacticalteam.ttt_backend.domain.model.Rank;
import de.tacticalteam.ttt_backend.domain.model.SquadMember;
import de.tacticalteam.ttt_backend.domain.port.out.EventOutPort;
import de.tacticalteam.ttt_backend.domain.port.out.SquadDirectoryOutPort;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({ "local", "test" })
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventOutPort eventOutPort;

    @MockitoBean
    private SquadDirectoryOutPort squadDirectory;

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
    void squadXmlListsSquadRanksWithAndWithoutTag() throws Exception {
        given(squadDirectory.fetchSquadMembers()).willReturn(List.of(
            new SquadMember("76561190000000001", "Jäger", Rank.VETERAN),
            new SquadMember("76561190000000002", "Neuling", Rank.REKRUT)));
        var member = "<email>N/A</email><icq>N/A</icq><remark>Veteran</remark></member>";

        mockMvc.perform(get("/squadxml/squad.xml"))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/xml;charset=UTF-8"))
            .andExpect(content().string("<?xml version=\"1.0\" encoding=\"UTF-8\"?><!DOCTYPE squad SYSTEM \"squad.dtd\">"
                + "<squad nick=\"TTT\"><name>Tactical Training Team</name><email>kontakt@tacticalteam.de</email>"
                + "<web>tacticalteam.de</web><picture>logo.paa</picture><title>Tactical Training Team</title>"
                + "<member id=\"76561190000000001\" nick=\"Jäger\"><name>Jäger</name>" + member
                + "<member id=\"76561190000000001\" nick=\"[TTT] Jäger\"><name>[TTT] Jäger</name>" + member
                + "</squad>"));
        mockMvc.perform(get("/squadxml_tvt/squad.xml"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<picture>logo_subdued.paa</picture>")));
    }

    @Test
    void squadXmlFilesArePublic() throws Exception {
        mockMvc.perform(get("/squadxml/logo.paa"))
            .andExpect(status().isOk());
        mockMvc.perform(get("/squadxml/squad.dtd"))
            .andExpect(status().isOk());
        mockMvc.perform(get("/squadxml_tvt/logo_subdued.paa"))
            .andExpect(status().isOk());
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
