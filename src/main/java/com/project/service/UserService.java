package com.project.service;

import com.project.dto.*;
import com.project.entity.User;

/**
 * 用户服务接口
 * <p>
 * 提供用户登录认证及用户管理相关功能。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public interface UserService {

    /**
     * 用户登录
     * <p>
     * 根据用户名和密码进行认证：
     * <ol>
     *   <li>查询用户是否存在</li>
     *   <li>校验密码是否匹配</li>
     *   <li>生成JWT Token</li>
     *   <li>更新最后登录时间</li>
     *   <li>返回登录响应</li>
     * </ol>
     *
     * @param userName 用户名
     * @param password 密码（明文）
     * @return 登录响应结果，包含JWT Token和用户信息
     */
    Result<LoginVO> login(String userName, String password);

    /**
     * 根据用户名查询用户
     *
     * @param userName 用户名
     * @return User对象，不存在返回null
     */
    User findByUserName(String userName);

    /**
     * 更新用户最后登录时间
     *
     * @param userId 用户ID
     */
    void updateLastLoginTime(String userId);

    /**
     * 分页查询用户列表
     *
     * @param pageRequest 分页参数 + 关键字
     * @return 分页结果
     */
    PageResult<User> selectUserList(PageRequest pageRequest);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户详情
     */
    User selectUserById(String id);

    /**
     * 新增用户
     * <p>
     * 内部将UserAddDto转为User实体，自动生成id/createdDate/updateDate，密码BCrypt加密。
     *
     * @param dto 新增用户请求参数
     * @return 影响行数
     */
    int insertUser(UserAddDto dto);

    /**
     * 更新用户
     * <p>
     * 内部将UserUpdateDto转为User实体，只更新前端传入的字段，不传的字段保留原值。
     *
     * @param dto 修改用户请求参数
     * @return 影响行数
     */
    int updateUser(UserUpdateDto dto);

    /**
     * 逻辑删除用户（将status置为"禁用"）
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteUser(String id);
}
