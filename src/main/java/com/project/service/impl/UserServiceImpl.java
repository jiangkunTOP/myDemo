package com.project.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.project.dto.*;
import com.project.entity.Log;
import com.project.entity.User;
import com.project.enums.BizCodeEnum;
import com.project.mapper.LogMapper;
import com.project.mapper.UserMapper;
import com.project.service.OperationLogService;
import com.project.service.UserService;
import com.project.util.IpUtils;
import com.project.util.JwtUtil;
import com.project.util.SecurityUtils;
import com.project.util.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 用户服务实现类
 * <p>
 * 提供用户登录认证及用户管理的业务实现。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private LogMapper logMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Override
    public Result<LoginVO> login(String userName, String password) {
        // 1. 查询用户是否存在
        User user = userMapper.findByUserName(userName);
        if (user == null) {
            return Result.fail(BizCodeEnum.RESOURCE_NOT_FOUND, "用户名或密码错误");
        }

        // 2. 校验账号状态
        if ("禁用".equals(user.getStatus())) {
            return Result.fail(BizCodeEnum.ACCOUNT_DISABLED);
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(password, user.getPassWord())) {
            return Result.fail(BizCodeEnum.RESOURCE_NOT_FOUND, "用户名或密码错误");
        }

        // 4. 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUserName(), user.getName(), user.getRole());

        // 5. 更新最后登录时间
        updateLastLoginTime(user.getId());

        // 6. 组装返回结果
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setUserName(user.getUserName());
        loginVO.setName(user.getName());
        loginVO.setRole(user.getRole());

        log.info("用户登录成功: userName={}, name={}", userName, user.getName());

        // 7. 记录详细的登录操作日志
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String detail = String.format("用户 %s 于 %s 登录系统", userName, now);
        saveOperationLog(detail, "用户登录", null);

        return Result.successWithToken(loginVO, null, token);
    }

    @Override
    public User findByUserName(String userName) {
        return userMapper.findByUserName(userName);
    }

    @Override
    public void updateLastLoginTime(String userId) {
        User user = new User();
        user.setId(userId);
        user.setLastTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    public PageResult<User> selectUserList(PageRequest pageRequest) {
        // 1. 查询总数
        Long total = userMapper.selectUserCount(pageRequest);
        // 2. 查询当前页数据
        List<User> list = userMapper.selectUserList(pageRequest);
        // 3. 组装分页结果
        PageResult<User> pageResult = new PageResult<>();
        pageResult.setTotal(total == null ? 0 : total);
        pageResult.setRecords(list);
        pageResult.setPage(pageRequest.getPageNum());
        pageResult.setPageSize(pageRequest.getPageSize());
        return pageResult;
    }

    @Override
    public User selectUserById(String id) {
        return userMapper.selectUserById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUser(UserAddDto dto) {
        // DTO转Entity
        User user = new User();
        user.setId(String.valueOf(IdWorker.getId()));
        user.setUserName(dto.getUserName());
        user.setPassWord(dto.getPassWord());
        user.setName(dto.getName());
        user.setRole(dto.getRole());
        user.setDept(dto.getDept());
        user.setEmail(dto.getEmail());

        // 1. 密码加密存储
        if (user.getPassWord() != null && !user.getPassWord().isEmpty()) {
            user.setPassWord(passwordEncoder.encode(user.getPassWord()));
        }
        // 2. 设置默认值和初始时间
        if (user.getStatus() == null || user.getStatus().isEmpty()) {
            user.setStatus("启用");
        }
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedDate(now);
        user.setUpdateDate(now);
        // 3. 执行插入
        int result = userMapper.insertUser(user);

        // 4. 记录详细的新增操作日志
        if (result > 0) {
            String operator = SecurityUtils.getUserId();
            if (operator == null) {
                operator = "anonymous";
            }
            String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String detail = String.format("用户 %s 于 %s 新增了用户：%s（%s），部门：%s，角色：%s",
                    operator, nowStr, dto.getName(), dto.getUserName(),
                    dto.getDept() != null ? dto.getDept() : "未设置",
                    dto.getRole() != null ? dto.getRole() : "未设置");
            saveOperationLog(detail, "新增用户", null);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUser(UserUpdateDto dto) {
        // 1. 查询现有用户（获取未传字段的原值）
        User existUser = userMapper.selectUserById(dto.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在，无法更新");
        }

        // 2. DTO转Entity，只更新前端传入的字段，未传的保留原值
        User user = new User();
        user.setId(dto.getId());
        user.setUserName(dto.getUserName() != null ? dto.getUserName() : existUser.getUserName());
        user.setName(dto.getName() != null ? dto.getName() : existUser.getName());
        user.setRole(dto.getRole() != null ? dto.getRole() : existUser.getRole());
        user.setDept(dto.getDept() != null ? dto.getDept() : existUser.getDept());
        user.setEmail(dto.getEmail() != null ? dto.getEmail() : existUser.getEmail());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : existUser.getStatus());
        // 密码：传了则重新加密，没传则保留原值
        user.setPassWord(dto.getPassWord() != null && !dto.getPassWord().isEmpty()
                ? dto.getPassWord() : existUser.getPassWord());
        user.setCreatedDate(existUser.getCreatedDate());

        // 3. 密码加密
        if (dto.getPassWord() != null && !dto.getPassWord().isEmpty()) {
            user.setPassWord(passwordEncoder.encode(user.getPassWord()));
        }
        // 4. 更新修改时间
        user.setUpdateDate(LocalDateTime.now());
        // 5. 执行更新
        int result = userMapper.updateUser(user);

        // 6. 记录详细的修改操作日志
        if (result > 0) {
            String operator = SecurityUtils.getUserId();
            if (operator == null) {
                operator = "anonymous";
            }
            String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // 逐字段对比，记录修改了哪些内容
            StringBuilder changes = new StringBuilder();
            appendChange(changes, "姓名", existUser.getName(), dto.getName());
            appendChange(changes, "用户名", existUser.getUserName(), dto.getUserName());
            appendChange(changes, "角色", existUser.getRole(), dto.getRole());
            appendChange(changes, "部门", existUser.getDept(), dto.getDept());
            appendChange(changes, "邮箱", existUser.getEmail(), dto.getEmail());
            appendChange(changes, "状态", existUser.getStatus(), dto.getStatus());

            String changeDesc = changes.length() > 0 ? changes.toString() : "未修改任何字段";
            String detail = String.format("用户 %s 于 %s 修改了用户 ID=%s（%s）：%s",
                    operator, nowStr, dto.getId(), existUser.getName(), changeDesc);
            saveOperationLog(detail, "修改用户", null);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUser(String id) {
        // 先查一下用户信息（用于日志和后续判断）
        User existUser = userMapper.selectUserById(id);
        if (existUser == null) {
            throw new RuntimeException("用户不存在，无法删除");
        }

        // 逻辑删除：将status置为"禁用"，不会物理删除
        int result = userMapper.deleteUser(id, "禁用");

        // 记录详细的删除操作日志
        if (result > 0) {
            String operator = SecurityUtils.getUserId();
            if (operator == null) {
                operator = "anonymous";
            }
            String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String detail = String.format("用户 %s 于 %s 删除了用户 ID=%s（%s，%s），已逻辑禁用",
                    operator, nowStr, id, existUser.getUserName(), existUser.getName());
            saveOperationLog(detail, "删除用户", null);
        }

        return result;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 保存详细操作日志到数据库
     *
     * @param detail     详细行为描述（如：用户 admin 于 2026-05-28 17:30:00 新增了用户：张三（zhangsan））
     * @param action     操作名称（如：用户登录、新增用户、修改用户、删除用户）
     * @param request    当前HTTP请求（可选，为null时会自动获取）
     */
    private void saveOperationLog(String detail, String action, HttpServletRequest request) {
        try {
            if (request == null) {
                request = ServletUtils.getRequest();
            }
            Log logEntry = new Log();
            logEntry.setId(String.valueOf(IdWorker.getId()));
            logEntry.setDescription(action);
            logEntry.setContent(detail);
            logEntry.setCreateDate(LocalDateTime.now());
            logEntry.setIp(request != null ? IpUtils.getIpAddr(request) : "unknown");
            logEntry.setOperator(SecurityUtils.getUserId() != null ? SecurityUtils.getUserId() : "anonymous");
            // 方法名
            String methodName = request != null ? request.getMethod() + " " + request.getRequestURI() : "unknown";
            logEntry.setMethodName(methodName);
            logEntry.setParams("{}");
            logEntry.setResult("{}");
            logEntry.setCostTime("0ms");

            operationLogService.save(logEntry);
            log.info("操作日志已保存: {}", detail);
        } catch (Exception e) {
            log.error("保存操作日志失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 对比新旧值，如果不同则追加到修改描述中
     * <p>
     * 用于生成 "姓名从'张三'改为'李四'" 这样的详细变更记录。
     *
     * @param changes   StringBuilder，追加变更描述
     * @param fieldName 字段中文名
     * @param oldVal    旧值
     * @param newVal    新值
     */
    private void appendChange(StringBuilder changes, String fieldName, String oldVal, String newVal) {
        if (newVal != null && !newVal.equals(oldVal)) {
            if (changes.length() > 0) {
                changes.append("；");
            }
            changes.append(String.format("%s从'%s'改为'%s'", fieldName, oldVal != null ? oldVal : "", newVal));
        }
    }
}
