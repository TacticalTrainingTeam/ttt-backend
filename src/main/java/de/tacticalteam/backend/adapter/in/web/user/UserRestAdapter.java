package de.tacticalteam.backend.adapter.in.web.user;

import java.util.List;

import org.jspecify.annotations.NullMarked;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import de.tacticalteam.backend.adapter.in.web.UserDto;
import de.tacticalteam.backend.adapter.in.web.UsersApi;
import de.tacticalteam.backend.domain.port.in.UserInPort;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@NullMarked
public class UserRestAdapter implements UsersApi {

    private final UserWebMapper userWebMapper;
    private final UserInPort userInPort;

    @Override
    public ResponseEntity<List<UserDto>> getUsers(Boolean includeUsersWithoutRoles) {
        return ResponseEntity.ok(userInPort.getUsers(includeUsersWithoutRoles)
            .stream()
            .map(userWebMapper::toDto)
            .toList());
    }
}
