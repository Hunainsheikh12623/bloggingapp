package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Role;
import com.blog.bloggingapp.repository.RoleRepository;
import com.blog.bloggingapp.service.RoleService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Role createRole(Role role) {
        return roleRepository.save(role);
    }

    @Override
    public Role getRoleById(Integer roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found with id: " + roleId));
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public List<Role> getActiveRoles() {
        return roleRepository.findByIsActive(true);
    }

    @Override
    public Role updateRole(Integer roleId, Role role) {
        Role existing = getRoleById(roleId);
        existing.setRoleType(role.getRoleType());
        existing.setIsActive(role.getIsActive());
        return roleRepository.save(existing);
    }

    @Override
    public void deleteRole(Integer roleId) {
        getRoleById(roleId);
        roleRepository.deleteById(roleId);
    }

    @Override
    public Role toggleRoleStatus(Integer roleId) {
        Role role = getRoleById(roleId);
        role.setIsActive(!role.getIsActive());
        return roleRepository.save(role);
    }
}
