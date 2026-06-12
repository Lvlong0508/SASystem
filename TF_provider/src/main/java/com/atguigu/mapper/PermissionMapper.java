package com.atguigu.mapper;

import java.util.List;

public interface PermissionMapper {
    public int getRoleIdByRole(String role);
    public List<Integer> getPermissionIdByRoleId(int role_id);
    public String getPermissionById(int id);
}
