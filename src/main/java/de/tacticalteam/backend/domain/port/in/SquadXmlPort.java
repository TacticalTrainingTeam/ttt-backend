package de.tacticalteam.backend.domain.port.in;

import de.tacticalteam.backend.domain.model.squad.Squad;

public interface SquadXmlPort {

    Squad getTttSquad();

    Squad getTttSubduedSquad();
}
