package de.tacticalteam.backend.adapter.in.web.squadxml;

import org.jspecify.annotations.NullMarked;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import de.tacticalteam.backend.adapter.in.web.squadxml.api.SquadXmlApi;
import de.tacticalteam.backend.domain.model.squad.SquadXml;
import de.tacticalteam.backend.domain.port.in.SquadXmlInPort;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@NullMarked
public class SquadXmlAdapter implements SquadXmlApi {

    private final SquadXmlInPort squadXmlInPort;

    @Override
    public ResponseEntity<String> tvtSquadXml() {
        return xmlResponse(squadXmlInPort.getTttSubduedSquad());
    }

    @Override
    public ResponseEntity<String> squadXml() {
        return xmlResponse(squadXmlInPort.getTttSquad());
    }

    private ResponseEntity<String> xmlResponse(SquadXml squadXml) {
        var xml = SquadXmlRenderer.render(squadXml);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_XML)
            .body(xml);
    }
}
