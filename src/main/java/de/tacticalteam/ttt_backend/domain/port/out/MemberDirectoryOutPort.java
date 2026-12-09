package de.tacticalteam.ttt_backend.domain.port.out;

import java.util.List;

import de.tacticalteam.ttt_backend.domain.model.DirectoryMember;

public interface MemberDirectoryOutPort {

    List<DirectoryMember> fetchMembers();
}
