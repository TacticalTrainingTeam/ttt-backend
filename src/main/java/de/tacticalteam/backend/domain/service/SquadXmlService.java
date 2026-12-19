package de.tacticalteam.backend.domain.service;

import org.springframework.stereotype.Service;

import de.tacticalteam.backend.domain.model.squad.SquadXml;
import de.tacticalteam.backend.domain.port.in.SquadXmlInPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SquadXmlService implements SquadXmlInPort {

    private final UserService userService;

    @Override
    public SquadXml getTttSquad() {
        return SquadXml.ttt()
            .withMembers(userService.getMembers());
    }

    @Override
    public SquadXml getTttSubduedSquad() {
        return SquadXml.tttSubdued()
            .withMembers(userService.getMembers());
    }
}
