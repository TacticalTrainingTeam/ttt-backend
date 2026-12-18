package de.tacticalteam.backend.adapter.in.squadxml;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import de.tacticalteam.backend.adapter.in.squadxml.api.SquadXmlApi;
import de.tacticalteam.backend.domain.model.squad.Squad;
import de.tacticalteam.backend.domain.port.in.SquadXmlPort;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class SquadXmlAdapter implements SquadXmlApi {

    private final SquadXmlPort squadXmlPort;

    @Override
    public ResponseEntity<String> tvtSquadXml() {
        return xmlResponse(squadXmlPort.getTttSquad());
    }

    @Override
    public ResponseEntity<String> squadXml() {
        return xmlResponse(squadXmlPort.getTttSubduedSquad());
    }

    private ResponseEntity<String> xmlResponse(Squad squad) {
        var squadXmlRenderer = new SquadXmlRenderer();
        var xml = squadXmlRenderer.render(squad);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_XML)
            .body(xml);
    }
}
