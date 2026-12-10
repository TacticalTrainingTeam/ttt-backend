package de.tacticalteam.ttt_backend.domain.port.in;

import java.util.List;

import de.tacticalteam.ttt_backend.domain.model.SquadMember;

public interface SquadInPort {

    List<SquadMember> getSquadMembers();
}
