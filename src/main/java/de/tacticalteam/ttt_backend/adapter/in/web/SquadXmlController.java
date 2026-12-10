package de.tacticalteam.ttt_backend.adapter.in.web;

import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import de.tacticalteam.ttt_backend.domain.model.SquadMember;
import de.tacticalteam.ttt_backend.domain.port.in.SquadInPort;
import lombok.RequiredArgsConstructor;

/** Arma 3 squad.xml; logo.paa and squad.dtd lie next to it in static/ */
@RestController
@RequiredArgsConstructor
class SquadXmlController {

    private static final MediaType XML = new MediaType(MediaType.APPLICATION_XML, StandardCharsets.UTF_8);
    private static final String SQUAD_NAME = "Tactical Training Team";
    private static final String NOT_APPLICABLE = "N/A";

    private final SquadInPort squadInPort;

    @GetMapping("/squadxml/squad.xml")
    ResponseEntity<String> squad() {
        return squadXml("logo.paa");
    }

    @GetMapping("/squadxml_tvt/squad.xml")
    ResponseEntity<String> subduedSquad() {
        return squadXml("logo_subdued.paa");
    }

    private ResponseEntity<String> squadXml(String picture) {
        return ResponseEntity.ok().contentType(XML).body(render(picture, squadInPort.getSquadMembers()));
    }

    private static String render(String picture, List<SquadMember> members) {
        var output = new StringWriter();
        try {
            var xml = XMLOutputFactory.newFactory().createXMLStreamWriter(output);
            xml.writeStartDocument("UTF-8", "1.0");
            xml.writeDTD("<!DOCTYPE squad SYSTEM \"squad.dtd\">");
            xml.writeStartElement("squad");
            xml.writeAttribute("nick", "TTT");
            element(xml, "name", SQUAD_NAME);
            element(xml, "email", "kontakt@tacticalteam.de");
            element(xml, "web", "tacticalteam.de");
            element(xml, "picture", picture);
            element(xml, "title", SQUAD_NAME);
            for (var prefix : List.of("", "[TTT] ")) {
                for (var member : members) {
                    var nick = prefix + member.nick();
                    xml.writeStartElement("member");
                    xml.writeAttribute("id", member.steamId());
                    xml.writeAttribute("nick", nick);
                    element(xml, "name", nick);
                    element(xml, "email", NOT_APPLICABLE);
                    element(xml, "icq", NOT_APPLICABLE);
                    element(xml, "remark", rankLabel(member));
                    xml.writeEndElement();
                }
            }
            xml.writeEndElement();
            xml.writeEndDocument();
            xml.close();
            return output.toString();
        } catch (XMLStreamException e) {
            throw new IllegalStateException("Unable to render squad.xml", e);
        }
    }

    private static void element(XMLStreamWriter xml, String name, String value) throws XMLStreamException {
        xml.writeStartElement(name);
        xml.writeCharacters(value);
        xml.writeEndElement();
    }

    /** OFFIZIER becomes Offizier, as the rank groups are named in Authentik */
    private static String rankLabel(SquadMember member) {
        var rank = member.rank().name();
        return rank.charAt(0) + rank.substring(1).toLowerCase(Locale.ROOT);
    }
}
