package de.tacticalteam.ttt_backend.domain.service;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import de.tacticalteam.ttt_backend.domain.model.DirectoryMember;
import de.tacticalteam.ttt_backend.domain.model.Rank;
import de.tacticalteam.ttt_backend.domain.port.out.MemberDirectoryOutPort;
import de.tacticalteam.ttt_backend.domain.port.out.MemberStoreOutPort;

class MemberSyncServiceTest {

    private final MemberDirectoryOutPort directory = mock(MemberDirectoryOutPort.class);
    private final MemberStoreOutPort store = mock(MemberStoreOutPort.class);
    private final MemberSyncService service = new MemberSyncService(directory, store);

    @Test
    void storesFetchedMembers() {
        var members = List.of(new DirectoryMember("u-1", "Alpha", Rank.SOLDAT, null, LocalDate.of(2020, 1, 1), Set.of()));
        given(directory.fetchMembers()).willReturn(members);

        service.synchronize();

        verify(store).synchronize(members);
    }

    @Test
    void keepsRosterWhenDirectoryIsEmpty() {
        given(directory.fetchMembers()).willReturn(List.of());

        service.synchronize();

        verify(store, never()).synchronize(anyList());
    }

    @Test
    void keepsRosterWhenDirectoryFails() {
        given(directory.fetchMembers()).willThrow(new IllegalStateException("down"));

        service.synchronize();

        verify(store, never()).synchronize(anyList());
    }
}
