package de.tacticalteam.backend.domain.port.in;

import de.tacticalteam.backend.domain.model.squad.SquadXml;

public interface SquadXmlInPort {

    SquadXml getTttSquad();

    SquadXml getTttSubduedSquad();
}
