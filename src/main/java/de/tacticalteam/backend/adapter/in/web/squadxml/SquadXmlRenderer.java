package de.tacticalteam.backend.adapter.in.web.squadxml;

import java.io.StringWriter;
import java.util.Optional;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.model.squad.SquadXml;
import de.tacticalteam.backend.domain.model.user.User;
import lombok.experimental.UtilityClass;

@UtilityClass
public class SquadXmlRenderer {

    private static final String NOT_AVAILABLE = "N/A";
    private static final String TTT_TAG = "[TTT]";

    public String render(SquadXml squadXml) {
        StringWriter output = new StringWriter();
        try {
            XMLStreamWriter writer = XMLOutputFactory.newFactory()
                .createXMLStreamWriter(output);
            writer.writeStartDocument("UTF-8", "1.0");
            writer.writeDTD("<!DOCTYPE squad SYSTEM \"squad.dtd\">");
            writer.writeStartElement("squad");
            writer.writeAttribute("nick", squadXml.nick());
            writeElement(writer, "name", squadXml.name());
            writeElement(writer, "email", squadXml.email());
            writeElement(writer, "web", squadXml.web());
            writeElement(writer, "picture", squadXml.picture());
            writeElement(writer, "title", squadXml.title());
            for (User member : squadXml.members()) {
                writer.writeStartElement("member");
                writer.writeAttribute("id",
                    Optional.ofNullable(member.steamId())
                        .orElse(NOT_AVAILABLE));
                writer.writeAttribute("nick",
                    Optional.ofNullable(member.arma3Name())
                        .orElse(member.name()));
                writeElement(writer,
                    "name",
                    Optional.ofNullable(member.arma3Name())
                        .orElse(member.name()));
                writeElement(writer, "email", NOT_AVAILABLE);
                writeElement(writer, "icq", NOT_AVAILABLE);
                writeElement(writer,
                    "remark",
                    Optional.ofNullable(member.rank())
                        .map(Role::name)
                        .orElse(NOT_AVAILABLE));
                writer.writeEndElement();
            }
            for (User member : squadXml.members()) {
                writer.writeStartElement("member");
                writer.writeAttribute("id",
                    Optional.ofNullable(member.steamId())
                        .orElse(NOT_AVAILABLE));
                writer.writeAttribute("nick",
                    TTT_TAG + " " + Optional.ofNullable(member.arma3Name())
                        .orElse(member.name()));
                writeElement(writer,
                    "name",
                    TTT_TAG + " " + Optional.ofNullable(member.arma3Name())
                        .orElse(member.name()));
                writeElement(writer, "email", NOT_AVAILABLE);
                writeElement(writer, "icq", NOT_AVAILABLE);
                writeElement(writer,
                    "remark",
                    Optional.ofNullable(member.rank())
                        .map(Role::name)
                        .orElse(NOT_AVAILABLE));
                writer.writeEndElement();
            }
            writer.writeEndElement();
            writer.writeEndDocument();
            writer.close();
            return output.toString();
        } catch (XMLStreamException exception) {
            throw new IllegalStateException("Unable to generate squad XML", exception);
        }
    }

    private void writeElement(XMLStreamWriter writer, String name, String value) throws XMLStreamException {
        writer.writeStartElement(name);
        writer.writeCharacters(value);
        writer.writeEndElement();
    }
}
