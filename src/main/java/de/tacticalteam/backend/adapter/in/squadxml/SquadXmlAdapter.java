package de.tacticalteam.backend.adapter.in.squadxml;

import org.jspecify.annotations.NullMarked;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import de.tacticalteam.backend.adapter.in.squadxml.api.SquadXmlApi;
import de.tacticalteam.backend.domain.model.squad.SquadXml;
import de.tacticalteam.backend.domain.port.in.SquadXmlPort;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@NullMarked
public class SquadXmlAdapter implements SquadXmlApi {

    private final SquadXmlPort squadXmlPort;

    @Override
    public ResponseEntity<String> tvtSquadXml() {
        return xmlResponse(squadXmlPort.getTttSubduedSquad());
    }

    @Override
    public ResponseEntity<String> squadXml() {
        return xmlResponse(squadXmlPort.getTttSquad());
    }

    private ResponseEntity<String> xmlResponse(SquadXml squadXml) {
        var squadXmlRenderer = new SquadXmlRenderer();
        var xml = squadXmlRenderer.render(squadXml);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_XML)
            .body(xml);
    }
}
