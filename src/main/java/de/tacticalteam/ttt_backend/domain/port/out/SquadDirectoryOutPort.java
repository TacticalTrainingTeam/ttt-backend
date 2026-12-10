package de.tacticalteam.ttt_backend.domain.port.out;

import java.util.List;

import de.tacticalteam.ttt_backend.domain.model.SquadMember;

public interface SquadDirectoryOutPort {

    List<SquadMember> fetchSquadMembers();
}
