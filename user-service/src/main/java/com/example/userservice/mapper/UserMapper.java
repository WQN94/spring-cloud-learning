package com.example.userservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.userservice.entity.User;
import feign.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface UserMapper extends BaseMapper<User> {

    /**
     * 自定义查询 - 根据用户名查询用户
     * @param username
     * @return
     */
    @Select("select * from user where username = #{username} and deleted = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 自定义查询 - 根据年龄范围查询用户
     * @param minAge
     * @param maxAge
     * @return
     */
    List<User> selectByAgeRange(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);

    /**
     * 自定义查询 - 分页查询用户列表（复杂查询）
     * @param page
     * @param params
     * @return
     */
    IPage<User> selectUserPage(Page<User> page, @Param("params") Map<String, Object> params);

    /**
     * 自定义查询 - 统计用户年龄分布
     * @return
     */
    @Select("SELECT age, COUNT(*) as count FROM user WHERE deleted = 0 GROUP BY age")
    List<Map<String, Object>> selectAgeDistribution();
}
