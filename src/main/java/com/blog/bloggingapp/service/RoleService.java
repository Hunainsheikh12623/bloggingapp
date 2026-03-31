package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.Role;

import java.util.List;

public interface RoleService {
    Role createRole(Role role);
    Role getRoleById(Integer roleId);
    List<Role> getAllRoles();
    List<Role> getActiveRoles();
    Role updateRole(Integer roleId, Role role);
    void deleteRole(Integer roleId);
    Role toggleRoleStatus(Integer roleId);
}
