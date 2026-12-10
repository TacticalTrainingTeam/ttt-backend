package de.tacticalteam.ttt_backend.adapter.out.authentik;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.startsWith;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import de.tacticalteam.ttt_backend.configuration.AuthentikProperties;
import de.tacticalteam.ttt_backend.domain.model.Rank;
import de.tacticalteam.ttt_backend.domain.model.SquadMember;

@RestClientTest(components = AuthentikAdapter.class, properties = {
    "ttt.member-sync.enabled=true",
    "ttt.authentik.base-url=https://auth.example.test/api/v3",
    "ttt.authentik.api-token=secret",
    "ttt.authentik.rank-groups.offizier=11111111-1111-1111-1111-111111111111",
    "ttt.authentik.rank-groups.soldat=22222222-2222-2222-2222-222222222222"
})
@EnableConfigurationProperties(AuthentikProperties.class)
class AuthentikAdapterTest {

    @Autowired
    private AuthentikAdapter adapter;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void fetchesAllPagesAndMapsMembers() {
        server.expect(requestTo(startsWith("https://auth.example.test/api/v3/core/users/")))
            .andExpect(queryParam("page", "1"))
            .andExpect(header("Authorization", "Bearer secret"))
            .andRespond(withSuccess("""
                {"pagination": {"next": 2}, "results": [
                  {"uuid": "u-1", "username": "alpha", "name": "Alpha Anzeigename", "avatar": "https://cdn.discordapp.com/avatars/1/a.png",
                   "date_joined": "2015-04-01T10:00:00Z",
                   "groups": ["22222222-2222-2222-2222-222222222222", "11111111-1111-1111-1111-111111111111"],
                   "attributes": {"ttt": {"arma3name": "Alpha [TTT]"}}}
                ]}
                """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(startsWith("https://auth.example.test/api/v3/core/users/")))
            .andExpect(queryParam("page", "2"))
            .andRespond(withSuccess("""
                {"pagination": {"next": 0}, "results": [
                  {"uuid": "u-2", "username": "bravo", "name": "Bravo Anzeigename",
                   "avatar": "https://secure.gravatar.com/avatar/abc", "date_joined": "2020-01-01T10:00:00Z",
                   "groups": ["22222222-2222-2222-2222-222222222222"], "attributes": {}},
                  {"uuid": "u-3", "username": "charlie", "name": " ",
                   "groups": ["22222222-2222-2222-2222-222222222222"], "attributes": {"ttt": {"arma3name": "Charlie [TTT]"}}},
                  {"uuid": "u-4", "username": "nobody", "groups": [], "attributes": {}}
                ]}
                """, MediaType.APPLICATION_JSON));

        var members = adapter.fetchMembers();

        assertThat(members).hasSize(2);
        assertThat(members.getFirst().externalId()).isEqualTo("u-1");
        assertThat(members.getFirst().name()).isEqualTo("Alpha Anzeigename");
        assertThat(members.getFirst().rank()).isEqualTo(Rank.OFFIZIER);
        assertThat(members.getFirst().avatar()).isEqualTo("https://cdn.discordapp.com/avatars/1/a.png");
        assertThat(members.getFirst().memberSince()).isEqualTo(LocalDate.of(2015, 4, 1));
        assertThat(members.get(1).name()).isEqualTo("Bravo Anzeigename");
        assertThat(members.get(1).rank()).isEqualTo(Rank.SOLDAT);
        assertThat(members.get(1).avatar()).isNull();
        server.verify();
    }

    @Test
    void fetchesSquadMembersWithSteamIdAndArma3Name() {
        server.expect(requestTo(startsWith("https://auth.example.test/api/v3/sources/user_connections/all/")))
            .andExpect(queryParam("source__slug", "steam"))
            .andExpect(queryParam("page", "1"))
            .andRespond(withSuccess("""
                {"pagination": {"next": 0}, "results": [
                  {"pk": 1, "user": 10, "identifier": "https://steamcommunity.com/openid/id/76561190000000001"},
                  {"pk": 2, "user": 11, "identifier": "https://steamcommunity.com/openid/id/76561190000000002"},
                  {"pk": 3, "user": 12, "identifier": "not-a-steam-id"}
                ]}
                """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(startsWith("https://auth.example.test/api/v3/core/users/")))
            .andRespond(withSuccess("""
                {"pagination": {"next": 0}, "results": [
                  {"pk": 10, "uuid": "u-1", "name": "Alpha", "groups": ["11111111-1111-1111-1111-111111111111"],
                   "attributes": {"ttt": {"arma3name": "Alpha Arma"}}},
                  {"pk": 11, "uuid": "u-2", "name": "Bravo", "groups": ["22222222-2222-2222-2222-222222222222"],
                   "attributes": {"ttt": {"arma3name": " "}}},
                  {"pk": 12, "uuid": "u-3", "name": "Charlie", "groups": ["22222222-2222-2222-2222-222222222222"], "attributes": {}},
                  {"pk": 13, "uuid": "u-4", "name": "Delta", "groups": ["22222222-2222-2222-2222-222222222222"], "attributes": {}}
                ]}
                """, MediaType.APPLICATION_JSON));

        assertThat(adapter.fetchSquadMembers()).containsExactly(
            new SquadMember("76561190000000001", "Alpha Arma", Rank.OFFIZIER),
            new SquadMember("76561190000000002", "Bravo", Rank.SOLDAT));
        server.verify();
    }

    @Test
    void safeAvatarOnlyAcceptsHttpsWithoutGravatar() {
        assertThat(AuthentikAdapter.safeAvatar("https://cdn.discordapp.com/avatars/1/a.png")).isNotNull();
        assertThat(AuthentikAdapter.safeAvatar("http://cdn.discordapp.com/avatars/1/a.png")).isNull();
        assertThat(AuthentikAdapter.safeAvatar("data:image/svg+xml;base64,PHN2Zz4=")).isNull();
        assertThat(AuthentikAdapter.safeAvatar("https://www.gravatar.com/avatar/abc")).isNull();
        assertThat(AuthentikAdapter.safeAvatar("not a uri")).isNull();
    }
}
