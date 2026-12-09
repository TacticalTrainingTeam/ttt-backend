package de.tacticalteam.ttt_backend.domain.port.out;

import java.util.List;

import de.tacticalteam.ttt_backend.domain.model.DirectoryMember;
import de.tacticalteam.ttt_backend.domain.model.Roster;

public interface MemberStoreOutPort {

    Roster loadRoster();

    void synchronize(List<DirectoryMember> directoryMembers);
}
