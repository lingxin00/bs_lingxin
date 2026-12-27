package org.example.bs_lingxin.system.role.service.impl;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import org.example.bs_lingxin.system.role.dto.RolePageQueryDTO;
import org.example.bs_lingxin.system.role.dto.RoleSaveDTO;
import org.example.bs_lingxin.system.role.entity.Role;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.system.role.mapper.RoleMapper;
import org.example.bs_lingxin.system.role.service.RoleService;
import org.springframework.stereotype.Service;

import java.util.List;

/** 角色业务实现：角色查询与增删改 */
@Service
public class RoleServiceimpl implements RoleService {

    private final RoleMapper roleMapper;

    public RoleServiceimpl(RoleMapper roleMapper) {
        this.roleMapper = roleMapper;
    }

    /**
     * 分页查询角色
     */
    @Override
    public PageResult<Role> selectPage(RolePageQueryDTO rolePageQueryDTO) {
        // 限制最大跳转页码50页
        final long MAX_ALLOW_PAGE = 50;
        Long current = rolePageQueryDTO.getCurrent();
        Long size = rolePageQueryDTO.getSize();
        if (current == null || current < 1){
            throw new BusinessException(ResultCode.PAGE_INVALID);
        }
        if (size == null || size < 1){
            throw new BusinessException(ResultCode.PAGE_SIZE_INVALID);
        }
        if (current > MAX_ALLOW_PAGE){
            throw new BusinessException(ResultCode.PAGE_TOO_LARGE);
        }
        Long offset = (current-1) * size;
        List<Role> roles = roleMapper.selectRolePageOffset(rolePageQueryDTO, offset);
        Long total = roleMapper.selectRoleCount(rolePageQueryDTO);
        return PageResult.of(roles, total == null ? 0L : total, current, size);
    }

    /**
     * 根据ID查询角色
     * */
    @Override
    public Role selectId(Long id) {
        Role role = roleMapper.selectId(id);
        if (role == null){
            throw new BusinessException(ResultCode.ROLE_NOT_FOUND);
        }
        return role;
    }

    /**
     *精确查询单个角色
     * */
    @Override
    public Role selectOne(RolePageQueryDTO rolePageQueryDTO) {
        Role role = roleMapper.selectRoleOneByDto(rolePageQueryDTO);
        if (role == null){
            throw new BusinessException(ResultCode.DATA_EMPTY);
        }
        return role;
    }

    /**
     * 新增角色
     * */
    @Override
    public void addRole(RoleSaveDTO roleSaveDTO) {
        int i = roleMapper.insertRole(roleSaveDTO);
        if (i<1){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     * 修改角色
     * */
    @Override
    public void updateRole(Long id, RoleSaveDTO roleSaveDTO) {
        selectId(id);
        Role role = new Role();
        role.setId(id);
        role.setRoleName(roleSaveDTO.getRoleName());
        role.setRoleCode(roleSaveDTO.getRoleCode());
        role.setDescription(roleSaveDTO.getDescription());
        role.setStatus(roleSaveDTO.getStatus());
        int i = roleMapper.updateRole(role);
        if (i ==0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
    }

    /**
     *逻辑删除角色
     * */
    @Override
    public void removeRole(Long id) {
        selectId(id);
        int i = roleMapper.logicDeleteRole(id);
        if (i == 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
    }
}
