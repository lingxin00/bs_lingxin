package org.example.bs_lingxin.product.category.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.product.category.dto.CategoryPageQueryDTO;
import org.example.bs_lingxin.product.category.dto.CategorySaveDTO;
import org.example.bs_lingxin.product.category.entity.Category;
import org.example.bs_lingxin.product.category.service.CategoryService;
import org.example.bs_lingxin.product.category.vo.CategoryVO;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/tree")
    public Result<?> selectTree(@Valid @RequestParam CategoryPageQueryDTO categoryPageQueryDTO){
        List<Category> categories = categoryService.selectTree(categoryPageQueryDTO);
        return Result.success(buildTree(categories));
    }

    @GetMapping("/page")
    public Result<?> selectPage(@Valid @RequestParam CategoryPageQueryDTO categoryPageQueryDTO){
        IPage<Category> categoryIPage = categoryService.selectPage(categoryPageQueryDTO);
        List<CategoryVO> records = categoryIPage.getRecords().stream()
                .map(CategoryVO::new)
                .collect(Collectors.toList());

        return Result.success(buildPage(
                records,
                categoryIPage.getTotal(),
                categoryIPage.getCurrent(),
                categoryIPage.getSize()
        ));

    }

    @GetMapping("/{id}")
    public Result<?> selectId( @PathVariable Long id){
        Category category = categoryService.selectId(id);
        return Result.success(new CategoryVO(category));
    }

    @PostMapping("/add")
    public Result<?> add(@Valid @RequestParam CategorySaveDTO categorySaveDTO){
        categoryService.categoryadd(categorySaveDTO);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<?> categoryUpdate(@Valid @RequestParam CategorySaveDTO categorySaveDTO){
        categoryService.categoryupdate(categorySaveDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> categoryDelect(@PathVariable Long id){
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

    /**
     * 拼装分页返回结构，与 MerchantController.selectPage 保持一致
     */
    private Map<String, Object> buildPage(List<?> records, Long total, Long current, Long size) {
        long pages = 0L;
        if (total != null && total > 0) {
            pages = total % size == 0 ? total / size : total / size + 1;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("records", records);
        // 空结果也是正常业务，返回空列表 + total=0，不当作错误
        map.put("total", total == null ? 0L : total);
        map.put("pages", pages);
        map.put("current", current);
        map.put("size", size);
        return map;
    }
}
