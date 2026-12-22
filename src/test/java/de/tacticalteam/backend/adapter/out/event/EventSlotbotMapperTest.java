package de.tacticalteam.backend.adapter.out.event;

import de.tacticalteam.backend.adapter.out.event.slotbot.model.EventApiIdDto;
import de.tacticalteam.backend.adapter.out.event.slotbot.model.EventTypeApiDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class EventSlotbotMapperTest {

    private final EventSlotbotMapper mapper = new EventSlotbotMapperImpl();

    @ParameterizedTest
    @MethodSource("names")
    void splitsSourceNameIntoNameAndTags(String sourceName, String expectedName, List<String> expectedTags) {
        var event = mapper.toDomain(eventDto(sourceName));

        assertThat(event.name()).isEqualTo(expectedName);
        assertThat(event.tags()).isEqualTo(expectedTags);
    }

    static Stream<Arguments> names() {
        return Stream.of(arguments("SGA EloKa [Training][Lite]", "SGA EloKa", List.of("Training", "Lite")),
            arguments("Offiziers-Meeting (OM)", "Offiziers-Meeting (OM)", List.of()),
            arguments("Backtrack [Coop][Zeus]", "Backtrack", List.of("Coop", "Zeus")),
            arguments("Ersatzmission für \"Amphibious Warfare\" [Coop][NTF][nHC][Reforger]",
                "Ersatzmission für \"Amphibious Warfare\"",
                List.of("Coop", "NTF", "nHC", "Reforger")),
            arguments("[Intern] Indianerkreis IX 2026", "[Intern] Indianerkreis IX 2026", List.of()),
            arguments("QM Meeting", "QM Meeting", List.of()),
            arguments("OP Snow White [Coop]", "OP Snow White", List.of("Coop")),
            arguments("OP Pumakäfig [Coop][GM][nHC][Fuchs]", "OP Pumakäfig", List.of("Coop", "GM", "nHC", "Fuchs")),
            arguments("Modausschuss", "Modausschuss", List.of()),
            arguments("[sTs] - Operation Blood Money - Mission 4 (Arma Reforger)",
                "[sTs] - Operation Blood Money - Mission 4 (Arma Reforger)",
                List.of()),
            arguments("TTT Jahresabschlussevent - Die Rallye", "TTT Jahresabschlussevent - Die Rallye", List.of()),
            arguments("Beginn Winterpause [TTT]", "Beginn Winterpause", List.of()),

            // Spaces between, before and after the tags
            arguments("Backtrack [Coop] [Zeus]  [Tag n] ", "Backtrack", List.of("Coop", "Zeus", "Tag n")),
            arguments("Backtrack[Coop]", "Backtrack", List.of("Coop")),
            // Brackets both before and after the name
            arguments("[Intern] Backtrack [Coop]", "[Intern] Backtrack", List.of("Coop")),
            // [TTT] combined with actual tags
            arguments("Backtrack [TTT][Coop]", "Backtrack", List.of("Coop")),
            arguments("Backtrack [Coop][TTT][Zeus]", "Backtrack", List.of("Coop", "Zeus")),
            // Never results in an empty name
            arguments("[Intern]", "[Intern]", List.of()));
    }

    @Test
    void mapsRemainingFields() {
        var event = mapper.toDomain(eventDto("Backtrack"));

        assertThat(event.slotbotId()).isEqualTo(42);
        assertThat(event.startsAt()).isEqualTo(OffsetDateTime.of(2026, 12, 22, 19, 0, 0, 0, ZoneOffset.UTC));
        assertThat(event.type()).isEqualTo("Mission");
        assertThat(event.url()).isEqualTo(URI.create("https://events.tacticalteam.de/events/42"));
    }

    private static EventApiIdDto eventDto(String name) {
        return new EventApiIdDto(42L,
            false,
            name,
            LocalDateTime.of(2026, 12, 22, 19, 0),
            "Creator",
            new EventTypeApiDto("Mission", "#ffffff"),
            null,
            null,
            null,
            null,
            null,
            null,
            null);
    }
}
