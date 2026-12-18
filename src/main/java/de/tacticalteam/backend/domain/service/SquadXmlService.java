package de.tacticalteam.backend.domain.service;

import org.springframework.stereotype.Service;

import de.tacticalteam.backend.domain.model.squad.Squad;
import de.tacticalteam.backend.domain.port.in.SquadXmlPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SquadXmlService implements SquadXmlPort {

    private final UserService userService;

    @Override
    public Squad getTttSquad() {
        return Squad.ttt()
            .withMembers(userService.getMembers());
    }

    @Override
    public Squad getTttSubduedSquad() {
        return Squad.tttSubdued()
            .withMembers(userService.getMembers());
    }
}
