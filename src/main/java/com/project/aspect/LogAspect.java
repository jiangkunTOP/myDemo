package com.project.aspect;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.project.dto.LogOperation;
import com.project.entity.Log;
import com.project.mapper.LogMapper;
import com.project.util.IpUtils;
import com.project.util.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 操作日志切面
 * <p>
 * 拦截所有标注了 {@link LogOperation} 注解的Controller方法，
 * 自动记录操作日志到数据库（log_aspect表）。
 * <p>
 * 支持两种模式：
 * <ul>
 *   <li>{@code isSave=true}：由切面自动插入数据库（默认）</li>
 *   <li>{@code isSave=false}：不自动保存，由业务层手动处理（如登录接口）</li>
 * </ul>
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Aspect
@Component
public class LogAspect {

    private final ObjectMapper objectMapper;
    private final LogMapper logMapper;

    @Autowired
    public LogAspect(LogMapper logMapper, ObjectMapper objectMapper) {
        this.logMapper = logMapper;
        this.objectMapper = objectMapper;
    }

    /**
     * 环绕通知：拦截所有带 @LogOperation 注解的方法
     * <p>
     * 记录：操作描述、请求参数、返回结果、耗时、IP、操作人等
     */
    @Around("@annotation(logOperation)")
    public Object doAround(ProceedingJoinPoint joinPoint, LogOperation logOperation) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取当前请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        // 执行原方法
        Object result = joinPoint.proceed();

        // 计算耗时
        long costTime = System.currentTimeMillis() - startTime;

        // 需要切面自动保存时才记录
        if (logOperation.isSave()) {
            recordLog(joinPoint, logOperation, result, request, costTime);
        }

        return result;
    }

    /**
     * 记录操作日志到数据库
     */
    private void recordLog(ProceedingJoinPoint joinPoint, LogOperation logOperation,
                           Object result, HttpServletRequest request, long costTime) {
        try {
            Log log = new Log();

            // 操作描述
            String description = logOperation.value();

            // 接口路径（类名.方法名）
            String methodName = joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName();

            // 请求IP
            String ip = IpUtils.getIpAddr(request);

            // 操作人
            String userId = SecurityUtils.getUserId();
            if (userId == null) {
                userId = "anonymous";
            }

            // 请求参数（过滤掉ServletRequest/Response等不可序列化的对象）
            String params = extractCleanParams(joinPoint.getArgs());

            // 返回结果（截取前2000字符）
            String resultStr = (result != null) ? objectMapper.writeValueAsString(result) : "void/null";
            if (resultStr.length() > 2000) {
                resultStr = resultStr.substring(0, 2000);
            }

            log.setId(String.valueOf(IdWorker.getId()));
            log.setOperator(userId);
            log.setCreateDate(LocalDateTime.now());
            log.setDescription(description);
            log.setMethodName(methodName);
            log.setIp(ip);
            log.setParams(params);
            log.setResult(resultStr);
            log.setCostTime(costTime + "ms");

            // 异步插入数据库
            logMapper.insertLog(log);

        } catch (Exception e) {
            // 日志记录失败不能影响主业务流程，仅打印错误
            System.err.println("记录操作日志异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 过滤掉无法序列化的参数（ServletRequest/ServletResponse/MultipartFile等）
     */
    private String extractCleanParams(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        Object[] cleanArgs = Arrays.stream(args)
                .filter(arg -> !(arg instanceof jakarta.servlet.ServletRequest)
                        && !(arg instanceof jakarta.servlet.ServletResponse)
                        && !(arg instanceof org.springframework.web.multipart.MultipartFile))
                .toArray();
        try {
            String s = objectMapper.writeValueAsString(cleanArgs);
            return s.length() > 2000 ? s.substring(0, 2000) : s;
        } catch (Exception e) {
            return "params_serialize_error";
        }
    }
}
