package org.example.bs_lingxin.product.category.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.example.bs_lingxin.product.category.entity.Category;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 分类展示对象
 *
 * 数据方向：后端 → 前端。返回给前端的分类信息，children 字段用于拼装多级分类树。
 */
@Data
public class CategoryVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L; //版本号

    private Long id;
    private Long parentId;
    private String categoryName;
    private String categoryCode;
    private String icon;
    private Integer sortOrder;
    private Integer status;
    private List<CategoryVO> children;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 实体转 VO：只挑展示字段，isDeleted 等内部字段不外泄
     */
    public CategoryVO(Category category) {
        this.id = category.getId();
        this.parentId = category.getParentId();
        this.categoryName = category.getCategoryName();
        this.categoryCode = category.getCategoryCode();
        this.icon = category.getIcon();
        this.sortOrder = category.getSortOrder();
        this.status = category.getStatus();
        this.createTime = category.getCreateTime();
        this.updateTime = category.getUpdateTime();
        this.children = new ArrayList<>();
    }
}
