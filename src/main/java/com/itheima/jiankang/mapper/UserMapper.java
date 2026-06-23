package com.itheima.jiankang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.jiankang.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
