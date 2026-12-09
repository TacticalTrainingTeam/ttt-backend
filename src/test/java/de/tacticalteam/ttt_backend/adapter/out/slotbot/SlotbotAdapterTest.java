package de.tacticalteam.ttt_backend.adapter.out.slotbot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import de.tacticalteam.ttt_backend.configuration.SlotbotProperties;

@RestClientTest(components = SlotbotAdapter.class, properties = {
    "ttt.slotbot.base-url=https://slotbot.example.test/api/v1",
    "ttt.slotbot.api-token=secret",
    "ttt.slotbot.user-agent=ttt-backend-test",
    "ttt.slotbot.event-url-template=https://events.example.test/events/{id}",
    "ttt.slotbot.zone-id=Europe/Berlin"
})
@EnableConfigurationProperties(SlotbotProperties.class)
class SlotbotAdapterTest {

    @Autowired
    private SlotbotAdapter adapter;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void fetchesAndMapsVisibleEvents() {
        server.expect(requestTo("https://slotbot.example.test/api/v1/events?start=2026-12-08&end=2027-01-06"))
            .andExpect(header("slotbot-auth-token", "secret"))
            .andExpect(header("User-Agent", "ttt-backend-test"))
            .andRespond(withSuccess("""
                [
                  {"id": 25350, "name": "Operation Hill Jumper", "dateTime": "2026-12-10T18:30",
                   "missionLength": "2-3 Stunden", "eventType": {"name": "Coop", "color": "#ff0000"}, "hidden": false},
                  {"id": 25351, "name": "Geheim", "dateTime": "2026-12-11T18:30", "hidden": true}
                ]
                """, MediaType.APPLICATION_JSON));

        var events = adapter.fetchEvents(LocalDate.of(2026, 12, 8), LocalDate.of(2027, 1, 6));

        assertThat(events).singleElement().satisfies(event -> {
            assertThat(event.id()).isEqualTo(25350);
            assertThat(event.title()).isEqualTo("Operation Hill Jumper");
            assertThat(event.start().toString()).isEqualTo("2026-12-10T19:30+01:00[Europe/Berlin]");
            assertThat(event.durationHours()).isEqualTo(3);
            assertThat(event.type()).isEqualTo("Coop");
            assertThat(event.url()).isEqualTo("https://events.example.test/events/25350");
        });
        server.verify();
    }

    @Test
    void convertsUtcStartToLocalSummerTime() {
        server.expect(requestTo("https://slotbot.example.test/api/v1/events?start=2027-06-20&end=2027-07-19"))
            .andRespond(withSuccess("""
                [{"id": 25360, "name": "Sommerevent", "dateTime": "2027-07-01T17:30"}]
                """, MediaType.APPLICATION_JSON));

        var events = adapter.fetchEvents(LocalDate.of(2027, 6, 20), LocalDate.of(2027, 7, 19));

        assertThat(events).singleElement()
            .satisfies(event -> assertThat(event.start().toString()).isEqualTo("2027-07-01T19:30+02:00[Europe/Berlin]"));
        server.verify();
    }

    @Test
    void skipsRequestsWithoutToken() {
        var builder = RestClient.builder();
        var noRequestsExpected = MockRestServiceServer.bindTo(builder).build();
        var unconfigured = new SlotbotAdapter(builder, new SlotbotProperties(
            "https://slotbot.example.test/api/v1", "", "ttt-backend-test", "https://events.example.test/events/{id}", ZoneId.of("Europe/Berlin")));

        assertThat(unconfigured.fetchEvents(LocalDate.of(2026, 12, 8), LocalDate.of(2027, 1, 6))).isEmpty();
        noRequestsExpected.verify();
    }

    @Test
    void durationHoursUsesHighestNumber() {
        assertThat(SlotbotAdapter.durationHours("3h")).isEqualTo(3);
        assertThat(SlotbotAdapter.durationHours("ca. 2 - 4 Stunden")).isEqualTo(4);
        assertThat(SlotbotAdapter.durationHours("offen")).isNull();
        assertThat(SlotbotAdapter.durationHours(null)).isNull();
    }
}
