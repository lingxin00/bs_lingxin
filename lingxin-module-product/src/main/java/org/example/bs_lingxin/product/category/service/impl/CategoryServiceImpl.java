package org.example.bs_lingxin.product.category.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.common.enums.ResultCode;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.product.category.CategoryMapper;
import org.example.bs_lingxin.product.category.dto.CategoryPageQueryDTO;
import org.example.bs_lingxin.product.category.dto.CategorySaveDTO;
import org.example.bs_lingxin.product.category.entity.Category;
import org.example.bs_lingxin.product.category.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 商品分类业务实现：分类树、分页查询与分类增删改 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final RedisTemplate<String,Object> redisTemplate;
    private static final String CACHE_KEY = "category:all";
    /** 分类缓存基础有效期（分钟），实际在此基础上增加随机抖动 */
    private static final int CACHE_TTL_MINUTES = 10;

    public CategoryServiceImpl(CategoryMapper categoryMapper,RedisTemplate<String,Object> redisTemplate) {
        this.categoryMapper = categoryMapper;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 分类树数据：parentId 为空返回全量分类；传 parentId 返回完整子树（不含父节点本身）
     */
    @Override
    public List<Category> selectTree(CategoryPageQueryDTO dto) {
        List<Category> all = loadAll();
        if (all.isEmpty()) {
            return List.of();
        }
        Long parentId = dto.getParentId();
        if (parentId == null) {
            return all;
        }
        boolean parentExists = all.stream().anyMatch(c -> parentId.equals(c.getId()));
        if (!parentExists) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        Map<Long, List<Category>> childrenByParent = all.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(Category::getParentId));
        List<Category> result = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        visited.add(parentId);
        Deque<Long> queue = new ArrayDeque<>();
        queue.add(parentId);
        while (!queue.isEmpty()) {
            Long pid = queue.poll();
            for (Category child : childrenByParent.getOrDefault(pid, List.of())) {
                if (visited.add(child.getId())) {
                    result.add(child);
                    queue.add(child.getId());
                }
            }
        }
        return result;
    }

    /**
     * 分页查询分类列表
     * */
    @Override
    public PageResult<Category> selectPage(CategoryPageQueryDTO categoryPageQueryDTO) {
        // 限制最大跳转页码50页
        final long MAX_ALLOW_PAGE = 50;
        long current = categoryPageQueryDTO.getCurrent() == null ? 1L : categoryPageQueryDTO.getCurrent();
        if (current > MAX_ALLOW_PAGE) {
            throw new BusinessException(ResultCode.PAGE_TOO_LARGE);
        }
        long size = categoryPageQueryDTO.getSize() == null ? 10L : categoryPageQueryDTO.getSize();
        LambdaQueryWrapper<Category> wrapper = Wrappers.lambdaQuery(Category.class)
                .eq(categoryPageQueryDTO.getParentId() != null,Category::getParentId,categoryPageQueryDTO.getParentId())
                .eq(categoryPageQueryDTO.getId() != null,Category::getId,categoryPageQueryDTO.getId())
                .eq(categoryPageQueryDTO.getStatus() != null,Category::getStatus,categoryPageQueryDTO.getStatus())
                .like(StringUtils.hasText(categoryPageQueryDTO.getCategoryName()),Category::getCategoryName,categoryPageQueryDTO.getCategoryName())
                .like(StringUtils.hasText(categoryPageQueryDTO.getCategoryCode()),Category::getCategoryCode,categoryPageQueryDTO.getCategoryCode());
        Page<Category> page = new Page<>(current,size);
        Page<Category> result = categoryMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), current, size);
    }

    /**
     * id查询分类
     * */
    @Override
    public Category selectId(Long id) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(CACHE_KEY))) {
            Object cached = redisTemplate.opsForHash().get(CACHE_KEY, String.valueOf(id));
            if (cached instanceof Category category) {
                return category;
            }
        }
        Category category = categoryMapper.selectById(id);
        if (category == null){
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        return category;
    }

    /**
     * 新增分类
     * */
    @Override
    public void categoryadd(CategorySaveDTO categorySaveDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categorySaveDTO, category);
        category.setId(null);
        if (categoryMapper.insert(category) < 1){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
        // 写操作后删除整棵分类树缓存，下次读取回源重建
        redisTemplate.delete(CACHE_KEY);
    }

    /**
     * 修改分类
     * */
    @Override
    public void categoryupdate(Long id, CategorySaveDTO categorySaveDTO) {
        selectCategory(id);
        Category category = new Category();
        BeanUtils.copyProperties(categorySaveDTO,category);
        category.setId(id);
        if (categoryMapper.updateById(category) == 0){
            throw new BusinessException(ResultCode.DATA_WRITE_FAILED);
        }
        redisTemplate.delete(CACHE_KEY);
    }

    /**
     * 逻辑删除分类
     * */
    @Override
    public void categorydelect(Long id) {
        selectCategory(id);
        if (categoryMapper.deleteById(id) == 0){
            throw new BusinessException(ResultCode.DATA_DELETE_FAILED);
        }
        redisTemplate.delete(CACHE_KEY);
    }

    private void selectCategory(Long id){
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
    }

    /**
     * 读取分类缓存；未命中时从数据库整表加载并设置带抖动的过期时间
     */
    private List<Category> loadAll() {
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(CACHE_KEY))) {
            List<Category> all = categoryMapper.selectList(null);
            if (all.isEmpty()) {
                return List.of();
            }
            Map<String, Category> map = new HashMap<>();
            for (Category c : all) {
                map.put(String.valueOf(c.getId()), c);
            }
            redisTemplate.opsForHash().putAll(CACHE_KEY, map);
            redisTemplate.expire(CACHE_KEY,
                    CACHE_TTL_MINUTES + ThreadLocalRandom.current().nextInt(1, 11),
                    TimeUnit.MINUTES);
            return all;
        }
        return redisTemplate.opsForHash().values(CACHE_KEY).stream()
                .filter(Category.class::isInstance)
                .map(Category.class::cast)
                .toList();
    }
}
