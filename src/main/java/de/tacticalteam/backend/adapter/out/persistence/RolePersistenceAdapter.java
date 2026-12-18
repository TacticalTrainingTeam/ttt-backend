package de.tacticalteam.backend.adapter.out.persistence;

import java.util.List;

import org.springframework.stereotype.Component;

import de.tacticalteam.backend.adapter.out.persistence.jpa.RoleRepository;
import de.tacticalteam.backend.adapter.out.persistence.jpa.mapping.RoleMapper;
import de.tacticalteam.backend.domain.model.user.Role;
import de.tacticalteam.backend.domain.port.out.RolePersistencePort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RolePersistenceAdapter implements RolePersistencePort {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Override
    public List<Role> findAll() {
        return roleMapper.toDomain(roleRepository.findAll());
    }
}
