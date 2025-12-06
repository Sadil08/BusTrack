package com.busapp.backend.service;

import com.busapp.backend.entity.Role;
import com.busapp.backend.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@Service
public class RoleService {
    @Autowired
    private RoleRepository roleRepository;

    public List<Role> getAll() {
        return roleRepository.findAll();
    }

    public Role create(Role role) {
        // Add validation if needed, e.g., check unique name
        if (roleRepository.findByName(role.getName()) != null) {
            throw new RuntimeException("Role already exists");
        }
        return roleRepository.save(role);
    }

    // Add update/delete as needed
}