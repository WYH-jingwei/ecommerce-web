package com.ecommerce.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.Map;

/**
 * 系统用户 Mapper — 登录认证
 */
public interface UserMapper {

    /** 按用户名查用户 */
    @Select("SELECT id, username, password, role, display_name AS displayName FROM sys_user WHERE username = #{username}")
    Map<String, Object> findByUsername(@Param("username") String username);
}
