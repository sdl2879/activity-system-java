package com.campus.activity.common;

import lombok.Data;
import java.util.List;

/**
 * 分页结果类
 * 用于封装分页查询的结果，包括数据列表、总数、页码和每页数量
 *
 * @param <T> 泛型参数，表示列表中元素的类型
 */
@Data
public class PageResult<T> {
    /**
     * 数据列表
     * 当前页的数据记录集合
     */
    private List<T> list;

    /**
     * 总记录数
     * 符合查询条件的总记录数量
     */
    private long total;

    /**
     * 当前页码
     * 从1开始计算的当前页数
     */
    private long pageNum;

    /**
     * 每页显示数量
     * 每页最多显示的记录数
     */
    private long pageSize;

    /**
     * 将MyBatis-Plus的分页对象转换为PageResult对象
     * 用于将框架的分页结果转换为统一的返回格式
     *
     * @param page MyBatis-Plus的分页对象
     * @param <T> 泛型类型
     * @return PageResult对象
     */
    public static <T> PageResult<T> of(com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setList(page.getRecords());    // 设置当前页数据列表
        result.setTotal(page.getTotal());     // 设置总记录数
        result.setPageNum(page.getCurrent()); // 设置当前页码
        result.setPageSize(page.getSize());   // 设置每页显示数量
        return result;
    }

    /**
     * 手动创建PageResult对象（重载方法）
     * 用于非MyBatis-Plus分页场景，如手动分页或内存分页
     *
     * @param list 数据列表
     * @param total 总记录数
     * @param pageNum 当前页码
     * @param pageSize 每页显示数量
     * @param <T> 泛型类型
     * @return PageResult对象
     */
    public static <T> PageResult<T> of(List<T> list, long total, long pageNum, long pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setList(list);
        result.setTotal(total);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return result;
    }
}