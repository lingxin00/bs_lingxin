package org.example.bs_lingxin.product.category.service;

import java.util.List;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.product.category.dto.CategoryPageQueryDTO;
import org.example.bs_lingxin.product.category.dto.CategorySaveDTO;
import org.example.bs_lingxin.product.category.entity.Category;

public interface CategoryService {

    PageResult<Category> selectPage(CategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 分类树数据：parentId 为空返回全部分类；传 parentId 返回该分类下的完整子树（不含该分类本身）
     */
    List<Category> selectTree(CategoryPageQueryDTO categoryPageQueryDTO);

    Category selectId(Long id);

    void categoryadd(CategorySaveDTO categorySaveDTO);

    void categoryupdate(Long id, CategorySaveDTO categorySaveDTO);

    void categorydelect(Long id);
}
