package de.tacticalteam.backend.adapter.out.persistence;

import java.util.List;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import de.tacticalteam.backend.adapter.out.persistence.jpa.RoleRepository;
import de.tacticalteam.backend.adapter.out.persistence.jpa.mapping.RoleMapper;
import de.tacticalteam.backend.domain.model.role.Role;
import de.tacticalteam.backend.domain.port.out.RolePersistenceOutPort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RolePersistenceAdapter implements RolePersistenceOutPort {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Override
    public @NonNull List<Role> findAll() {
        return roleMapper.toDomain(roleRepository.findAll());
    }

    @Override
    public void updateRolesPartially(List<Role> roles) {
        roles.forEach(role -> roleRepository.upsertPartialRole(role.id(),
            role.code()
                .name(),
            role.type()
                .name(),
            role.name()));
    }

    @Override
    public void deleteAll(List<Role> roles) {
        roleRepository.deleteAllById(roles.stream()
            .map(Role::id)
            .toList());
    }
}
