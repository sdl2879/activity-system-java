package com.campus.activity.vo;

import lombok.Data;
import java.util.List;

/**
 * 标签树形结构 VO
 */
@Data
public class TagTreeVO {
    /** 分类ID */
    private Long categoryId;
    /** 分类名称 */
    private String categoryName;
    /** 分类颜色 */
    private String categoryColor;
    /** 分类图标 */
    private String categoryIcon;
    /** 该分类下的标签列表 */
    private List<TagItemVO> tags;

    @Data
    public static class TagItemVO {
        private Long id;
        private String name;
        private String color;
        private String icon;
    }
}