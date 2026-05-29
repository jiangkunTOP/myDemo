package com.project.controller;

import com.project.dto.*;
import com.project.entity.User;
import com.project.enums.BizCodeEnum;
import com.project.service.IdempotentService;
import com.project.service.UserService;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 * <p>
 * 提供用户登录认证以及用户的增删改查（CRUD）功能。
 * <ul>
 *   <li>登录接口不做JWT鉴权（白名单）</li>
 *   <li>CRUD接口需要JWT认证</li>
 *   <li>删除为逻辑删除（将status置为"禁用"），列表仍可见</li>
 * </ul>
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@Tag(name = "【用户管理】", description = "用户登录、用户增删改查接口")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private IdempotentService idempotentService;

    // ==================== 登录 ====================

    /**
     * 【接口用途】用户登录
     * <p>
     * 使用用户名和密码进行登录认证，成功后返回JWT Token。
     * 后续所有需要鉴权的接口需在请求头中携带 Authorization: Bearer {token}。
     * <p>
     * 【注意】此接口不做JWT鉴权（白名单），所有业务接口默认需要认证。
     *
     * @param req     登录请求体（userName/password）
     * @param request HTTP请求（用于获取traceId）
     * @return 登录结果，包含JWT Token和用户信息
     */
    @Operation(summary = "用户登录", description = "使用用户名密码登录，获取JWT Token")
    @PostMapping("/login")
    @ApiOperationSupport(author = "用户登录", order = 1)
    public Result<LoginVO> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        log.info("用户登录请求: userName={}", req.getUserName());
        return userService.login(req.getUserName(), req.getPassword());
    }

    // ==================== 用户列表（分页） ====================

    /**
     * 【接口用途】分页查询用户列表
     * <p>
     * 支持按关键字模糊搜索（用户名/姓名/部门）。
     * 已禁用的用户同样会显示在列表中（status为"禁用"）。
     *
     * @param pageRequest 分页参数（pageNum/pageSize/keyword）
     * @return 分页结果
     */
    @Operation(summary = "用户列表（分页）", description = "分页查询用户列表，支持关键字搜索，已禁用用户也可看到")
    @PostMapping("/list")
    @ApiOperationSupport(author = "用户列表（分页）", order = 2)
    public Result<PageResult<User>> list(@RequestBody PageRequest pageRequest) {
        log.info("查询用户列表: pageNum={}, pageSize={}, keyword={}",
                pageRequest.getPageNum(), pageRequest.getPageSize(), pageRequest.getKeyword());
        PageResult<User> pageResult = userService.selectUserList(pageRequest);
        return Result.success(pageResult);
    }

    // ==================== 用户详情 ====================

    /**
     * 【接口用途】根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户详情
     */
    @Operation(summary = "用户详情", description = "根据用户ID查询用户详细信息")
    @GetMapping("/detail")
    @ApiOperationSupport(author = "查询用户详情", order = 3)
    public Result<User> detail(@Parameter(description = "用户ID") @RequestParam("id") @NotBlank(message = "请求ID不能为空") String id) {
        log.info("查询用户详情: id={}", id);
        User user = userService.selectUserById(id);
        if (user == null) {
            return Result.fail(BizCodeEnum.RESOURCE_NOT_FOUND, "用户不存在");
        }
        return Result.success(user);
    }

    // ==================== 新增用户 ====================

    /**
     * 【接口用途】新增用户
     * <p>
     * 前端只需传入基本信息，id/createdDate/updateDate由后端自动生成，密码BCrypt加密存储。
     * 默认状态为"启用"。
     * 包含幂等校验：相同请求体的重复请求不会重复新增用户。
     *
     * @param dto      新增用户请求参数（userName/passWord/name/role/dept/email）
     * @param response HTTP响应（用于回写traceId）
     * @return 操作结果
     */
    @Operation(summary = "新增用户", description = "新增系统用户，密码自动BCrypt加密，默认状态启用，含幂等校验")
    @PostMapping("/add")
    @ApiOperationSupport(author = "新增用户", order = 4)
    public Result<String> add(@Valid @RequestBody UserAddDto dto,
                               HttpServletResponse response) {
        log.info("新增用户: userName={}, name={}", dto.getUserName(), dto.getName());

        // ========== 幂等校验前置 ==========
        IdempotentContext<Object> ctx = idempotentService.preHandleSimple(dto, response);
        if (ctx.isHit()) {
            log.info("幂等命中，返回缓存结果: traceId={}, requestId={}",
                    ctx.getTraceId(), ctx.getRequestId());
            return Result.success("幂等命中（重复请求）");
        }

        // 检查用户名是否已存在
        User existUser = userService.findByUserName(dto.getUserName());
        if (existUser != null) {
            return Result.fail(BizCodeEnum.RESOURCE_ALREADY_EXISTS, "用户名已存在");
        }

        int result = userService.insertUser(dto);
        if (result > 0) {
            idempotentService.postHandle(ctx, "新增用户成功", "新增用户成功");
            return Result.success("新增用户成功");
        }
        return Result.fail(BizCodeEnum.SYSTEM_ERROR, "新增用户失败");
    }

    // ==================== 修改用户 ====================

    /**
     * 【接口用途】修改用户信息
     * <p>
     * 前端只需传入要修改的字段（必须传id），没传的字段保持原值不变。
     * 传了password则重新加密，不传则不修改密码。
     * updateDate由后端自动更新。
     * 包含幂等校验：相同请求体的重复请求不会重复修改用户。
     *
     * @param dto      修改用户请求参数（必须含id）
     * @param response HTTP响应（用于回写traceId）
     * @return 操作结果
     */
    @Operation(summary = "修改用户", description = "修改用户信息，传密码则重新加密，不传则不修改密码，含幂等校验")
    @PostMapping("/update")
    @ApiOperationSupport(author = "修改用户", order = 5)
    public Result<String> update(@Valid @RequestBody UserUpdateDto dto,
                                  HttpServletResponse response) {
        log.info("修改用户: id={}, userName={}, name={}", dto.getId(), dto.getUserName(), dto.getName());

        // ========== 幂等校验前置 ==========
        IdempotentContext<Object> ctx = idempotentService.preHandleSimple(dto, response);
        if (ctx.isHit()) {
            log.info("幂等命中，返回缓存结果: traceId={}, requestId={}",
                    ctx.getTraceId(), ctx.getRequestId());
            return Result.success("幂等命中（重复请求）");
        }

        // 检查用户是否存在
        User existUser = userService.selectUserById(dto.getId());
        if (existUser == null) {
            return Result.fail(BizCodeEnum.RESOURCE_NOT_FOUND, "用户不存在");
        }

        int result = userService.updateUser(dto);
        if (result > 0) {
            idempotentService.postHandle(ctx, "修改用户成功", "修改用户成功");
            return Result.success("修改用户成功");
        }
        return Result.fail(BizCodeEnum.SYSTEM_ERROR, "修改用户失败");
    }

    // ==================== 删除用户（逻辑删除） ====================

    /**
     * 【接口用途】删除用户（逻辑删除）
     * <p>
     * 注意：此操作不会物理删除数据，仅将status置为"禁用"。
     * 禁用后用户无法登录，但在列表查询中依旧可见。
     * 包含幂等校验：相同用户ID的重复删除请求不会重复执行。
     *
     * @param dto       用户ID
     * @param response HTTP响应（用于回写traceId）
     * @return 操作结果
     */
    @Operation(summary = "删除用户（逻辑删除）",
            description = "将用户状态置为禁用（非物理删除），用户无法登录但列表仍可见，含幂等校验")
    @PostMapping("/delete")
    @ApiOperationSupport(author = "删除用户", order = 6)
    public Result<String> delete(@RequestBody UserDeleteDto dto,
                                 HttpServletResponse response) {
        log.info("删除用户（逻辑删除）: id={}", dto.getId());

        // ========== 幂等校验前置 ==========
        IdempotentContext<Object> ctx = idempotentService.preHandleSimple(dto.getId(), response);
        if (ctx.isHit()) {
            log.info("幂等命中，返回缓存结果: traceId={}, requestId={}",
                    ctx.getTraceId(), ctx.getRequestId());
            return Result.success("幂等命中（重复请求）");
        }

        User user = userService.selectUserById(dto.getId());
        if (user == null) {
            return Result.fail(BizCodeEnum.RESOURCE_NOT_FOUND, "用户不存在");
        }

        int result = userService.deleteUser(dto.getId());
        if (result > 0) {
            idempotentService.postHandle(ctx, "删除用户成功（已禁用）", "删除用户成功");
            return Result.success("删除用户成功（已禁用）");
        }
        return Result.fail(BizCodeEnum.SYSTEM_ERROR, "删除用户失败");
    }

    // ==================== 幂等测试 ====================

    /**
     * 【接口用途-测试】幂等校验测试接口
     * <p>
     * 使用 RequestWrapper 包装请求体，演示幂等校验的工作流程。
     * <p>
     * <b>测试流程：</b>
     * <ol>
     *   <li>第一次请求：正常执行，返回结果并保存幂等记录</li>
     *   <li>第二次请求（相同请求体）：命中幂等，直接返回第一次的缓存结果</li>
     * </ol>
     */
    @Operation(summary = "【测试】幂等校验测试接口",
            description = "相同请求体参数的重复请求不会重复执行业务，直接返回缓存结果")
    @PostMapping("/idempotent-test")
    public Result<Map<String, Object>> idempotentTest(
            @RequestBody RequestWrapper<Map<String, Object>> request,
            HttpServletResponse response) {

        IdempotentContext<Map<String, Object>> ctx =
                idempotentService.preHandle(request, response,
                        new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});

        if (ctx.isHit()) {
            log.info("幂等命中，返回缓存结果: traceId={}, requestId={}",
                    ctx.getTraceId(), ctx.getRequestId());
            return ctx.getResult();
        }

        log.info("执行幂等测试业务: traceId={}, requestId={}, data={}",
                ctx.getTraceId(), ctx.getRequestId(), request.getData());

        // 模拟耗时业务
        try {
            Thread.sleep(500);
        } catch (InterruptedException ignored) {
        }

        Map<String, Object> resultData = new HashMap<>();
        resultData.put("id", System.currentTimeMillis());
        resultData.put("traceId", ctx.getTraceId());
        resultData.put("requestId", ctx.getRequestId());
        resultData.put("payloadHash", ctx.getPayloadHash());
        resultData.put("data", request.getData());
        resultData.put("message", "业务已执行（非幂等命中）");

        return idempotentService.postHandle(ctx, resultData, "测试接口调用成功");
    }
}
