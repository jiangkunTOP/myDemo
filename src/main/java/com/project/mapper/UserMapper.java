package com.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.project.dto.PageRequest;
import com.project.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper
 * <p>
 * 提供用户信息的持久化操作。
 * 所有SQL均为手写XML，未使用MyBatis-Plus自动注入。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     *
     * @param userName 用户名
     * @return User对象，不存在返回null
     */
    User findByUserName(@Param("userName") String userName);

    /**
     * 分页查询用户列表（含已禁用用户）
     *
     * @param pageRequest 分页参数 + 查询条件
     * @return 用户列表
     */
    List<User> selectUserList(@Param("page") PageRequest pageRequest);

    /**
     * 查询用户总数（分页用）
     *
     * @param pageRequest 查询条件
     * @return 用户总数
     */
    Long selectUserCount(@Param("page") PageRequest pageRequest);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return User对象
     */
    User selectUserById(@Param("id") String id);

    /**
     * 新增用户
     *
     * @param user 用户实体
     * @return 影响行数
     */
    int insertUser(User user);

    /**
     * 更新用户
     *
     * @param user 用户实体
     * @return 影响行数
     */
    int updateUser(User user);

    /**
     * 逻辑删除（禁用）用户
     *
     * @param id 用户ID
     * @param status 状态值（"禁用"）
     * @return 影响行数
     */
    int deleteUser(@Param("id") String id, @Param("status") String status);
}
