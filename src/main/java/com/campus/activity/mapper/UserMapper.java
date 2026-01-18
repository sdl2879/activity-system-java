package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问层（Mapper）
 * 继承MyBatis-Plus的BaseMapper，自动拥有CRUD等基础数据库操作方法
 */
@Mapper // 标识为MyBatis的Mapper接口，让Spring能扫描并创建代理对象
public interface UserMapper extends BaseMapper<User> {
    // 无需编写基础CRUD方法，BaseMapper已提供：
    // selectById、insert、updateById、deleteById、selectPage等
}