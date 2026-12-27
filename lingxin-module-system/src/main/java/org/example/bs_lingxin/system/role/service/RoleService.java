package org.example.bs_lingxin.system.role.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.system.role.dto.RolePageQueryDTO;
import org.example.bs_lingxin.system.role.dto.RoleSaveDTO;
import org.example.bs_lingxin.system.role.entity.Role;

public interface RoleService {

    PageResult<Role> selectPage(RolePageQueryDTO rolePageQueryDTO);

    Role selectId(Long id);

    Role selectOne(RolePageQueryDTO rolePageQueryDTO);

    void addRole(RoleSaveDTO roleSaveDTO);

    void updateRole(Long id, RoleSaveDTO roleSaveDTO);

    void removeRole(Long id);

}
