package org.example.bs_lingxin.product.category.controller;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.category.dto.CategoryPageQueryDTO;
import org.example.bs_lingxin.product.category.dto.CategorySaveDTO;
import org.example.bs_lingxin.product.category.entity.Category;
import org.example.bs_lingxin.product.category.service.CategoryService;
import org.example.bs_lingxin.product.category.vo.CategoryVO;
import org.springframework.web.bind.annotation.*;


/** 商品分类接口：分类树、分页查询及分类增删改 */
@Slf4j
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** 按父分类查询子分类树 */
    @GetMapping("/tree")
    public Result<Object> selectTree(@Valid @ModelAttribute CategoryPageQueryDTO categoryPageQueryDTO){
        List<Category> categories = categoryService.selectTree(categoryPageQueryDTO);
        return Result.success(buildTree(categories));
    }

    /** 分页查询商品分类 */
    @GetMapping("/page")
    public Result<PageResult<CategoryVO>> selectPage(@Valid @ModelAttribute CategoryPageQueryDTO categoryPageQueryDTO){
        PageResult<Category> page = categoryService.selectPage(categoryPageQueryDTO);
        return Result.success(page.map(CategoryVO::new));
    }

    /** 按 ID 查询分类详情 */
    @GetMapping("/{id}")
    public Result<CategoryVO> selectId(@PathVariable Long id){
        Category category = categoryService.selectId(id);
        return Result.success(new CategoryVO(category));
    }

    /** 新增商品分类 */
    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody CategorySaveDTO categorySaveDTO){
        categoryService.categoryadd(categorySaveDTO);
        return Result.success();
    }

    /** 修改商品分类 */
    @PutMapping("/{id}")
    public Result<Void> categoryUpdate(@PathVariable Long id, @Valid @RequestBody CategorySaveDTO categorySaveDTO){
        categoryService.categoryupdate(id, categorySaveDTO);
        return Result.success();
    }

    /** 逻辑删除商品分类 */
    @DeleteMapping("/{id}")
    public Result<Void> categoryDelect(@PathVariable Long id){
        categoryService.categorydelect(id);
        return Result.success();
    }

    /**
     * 实体列表转 VO 树：先逐个转 VO，再按 parentId 挂到父节点的 children 下，
     * 最后返回 parentId 为空（或在当前结果集中找不到父节点）的根节点列表。
     */
    private List<CategoryVO> buildTree(List<Category> categories) {
        List<CategoryVO> all = categories.stream()
                .map(CategoryVO::new)
                .collect(Collectors.toList());
        Map<Long, CategoryVO> voMap = all.stream()
                .collect(Collectors.toMap(CategoryVO::getId, vo -> vo));
        List<CategoryVO> roots = new ArrayList<>();
        for (CategoryVO vo : all) {
            Long parentId = vo.getParentId();
            CategoryVO parent = parentId == null ? null : voMap.get(parentId);
            if (parent == null) {
                roots.add(vo);
            } else {
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }
}
