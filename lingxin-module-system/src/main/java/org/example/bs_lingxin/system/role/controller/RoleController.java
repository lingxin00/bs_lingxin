package org.example.bs_lingxin.system.role.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.system.role.dto.RolePageQueryDTO;
import org.example.bs_lingxin.system.role.dto.RoleSaveDTO;
import org.example.bs_lingxin.system.role.entity.Role;
import org.example.bs_lingxin.system.role.service.RoleService;
import org.springframework.web.bind.annotation.*;

/** 角色接口：角色分页、详情及增删改 */
@Slf4j
@RestController
@RequestMapping("/api/role")
public class RoleController {
    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * 分页查询角色
     * */
    @GetMapping("/page")
    public Result<PageResult<Role>> selectPage(@Valid @ModelAttribute RolePageQueryDTO rolePageQueryDTO){
        return Result.success(roleService.selectPage(rolePageQueryDTO));
    }

    /**
     * 查询单个角色
     * */
    @GetMapping("/{id}")
    public Result<Role> selectId(@PathVariable Long id){
        return Result.success(roleService.selectId(id));
    }

    /**
     * 多条件查询单条角色
     * */
    @GetMapping("/getOne")
    public Result<Role> selectOne(@Valid @ModelAttribute RolePageQueryDTO rolePageQueryDTO){
        return Result.success(roleService.selectOne(rolePageQueryDTO));
    }

    /**
     * 新增角色
     * */
    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody RoleSaveDTO roleSaveDTO){
        roleService.addRole(roleSaveDTO);
        return Result.success();
    }

    /**
     *修改角色
     * */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RoleSaveDTO roleSaveDTO){
        roleService.updateRole(id, roleSaveDTO);
        return Result.success();
    }

    /**
     *逻辑删除角色
     * */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id){
        roleService.removeRole(id);
        return Result.success();
    }

}
