package de.tacticalteam.backend.domain.port.in;

import de.tacticalteam.backend.domain.model.squad.SquadXml;

public interface SquadXmlPort {

    SquadXml getTttSquad();

    SquadXml getTttSubduedSquad();
}
