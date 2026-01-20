package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.entity.ActivityTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动标签数据访问层（Mapper）
 * 继承MyBatis-Plus的BaseMapper，自动拥有标签表CRUD等基础数据库操作方法
 */
@Mapper // 标识为MyBatis的Mapper接口，Spring扫描创建代理对象
public interface ActivityTagMapper extends BaseMapper<ActivityTag> {
    // 基础CRUD方法由BaseMapper内置实现：
    // selectById、insert、updateById、deleteById、selectList等
}