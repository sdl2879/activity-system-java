package com.campus.activity.common;

import lombok.Data;
import java.util.List;

// 分页返回结果封装类，适配前端分页展示
@Data
public class PageResult<T> {
    // 当前页数据列表
    private List<T> list;
    // 总记录数
    private long total;
    // 当前页码
    private long pageNum;
    // 每页条数
    private long pageSize;

    /**
     * 静态工厂方法：将MyBatis-Plus的Page对象转换为自定义PageResult
     * @param page MyBatis-Plus分页查询结果
     * @return 自定义分页结果对象
     */
    public static <T> PageResult<T> of(com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setList(page.getRecords()); // 封装数据列表
        result.setTotal(page.getTotal());  // 封装总记录数
        result.setPageNum(page.getCurrent()); // 封装当前页
        result.setPageSize(page.getSize());   // 封装每页条数
        return result;
    }
}