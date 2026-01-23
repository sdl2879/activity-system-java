package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.entity.Registration;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动报名数据访问层（Mapper）
 * 继承MyBatis-Plus的BaseMapper，自动拥有报名表CRUD等基础数据库操作方法
 */
@Mapper // 标识为MyBatis的Mapper接口，Spring扫描创建代理对象
public interface RegistrationMapper extends BaseMapper<Registration> {
    // 基础CRUD方法由BaseMapper内置实现：
    // selectById、insert、updateById、deleteById、selectList等
}