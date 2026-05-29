package com.project.service.impl;

import com.project.util.IdempotentUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.project.dto.IdempotentContext;
import com.project.dto.RequestWrapper;
import com.project.dto.Result;
import com.project.entity.IdempotentRecord;
import com.project.enums.BizCodeEnum;
import com.project.mapper.IdempotentRecordMapper;
import com.project.service.IdempotentService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 幂等服务实现
 * <p>
 * 提供幂等校验的前置检查（preHandle）和后置保存（postHandle）。
 * <p>
 * <b>幂等策略：</b>
 * <ol>
 *   <li><b>payloadHash（请求体SHA-256）</b>：最优先。相同请求体视为重复请求</li>
 *   <li><b>traceId</b>：次优先，前端传入固定traceId时可用于幂等</li>
 *   <li><b>requestId</b>：兜底</li>
 * </ol>
 * 命中时返回缓存结果并记录日志（"重复请求-幂等命中"）。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@Service
public class IdempotentServiceImpl implements IdempotentService {

    @Autowired
    private IdempotentRecordMapper idempotentRecordMapper;

    @Autowired
    private IdempotentUtil idempotentUtil;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.registerModule(new JavaTimeModule());
        MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public <T> IdempotentContext<T> preHandle(
            RequestWrapper<?> request,
            HttpServletResponse response,
            Class<T> resultType) {

        IdempotentContext<T> ctx = new IdempotentContext<>();

        // ========== 1. traceId 处理（链路追踪，不做幂等key） ==========
        String traceId = request.getTraceId();
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        response.setHeader("X-Trace-Id", traceId);
        ctx.setTraceId(traceId);

        // ========== 2. 计算 payloadHash ==========
        String payloadHash = idempotentUtil.hash(request.getData());
        ctx.setPayloadHash(payloadHash);

        // ========== 3. 幂等判断（优先级：payloadHash > traceId > requestId） ==========
        IdempotentRecord record;
        String requestId = request.getRequestId();

        // 3a. 优先按 payloadHash 查（相同请求体 → 幂等命中）
        record = idempotentRecordMapper.findByPayloadHash(payloadHash);
        if (record != null) {
            log.info("幂等命中（payloadHash）: payloadHash={}, traceId={}", payloadHash, traceId);
            ctx.setRequestId(record.getRequestId());
            return hitAndLog(ctx, record, resultType, traceId);
        }

        // 3b. 其次按 traceId 查
        if (traceId != null && !traceId.isEmpty()) {
            record = idempotentRecordMapper.findByTraceId(traceId);
            if (record != null) {
                log.info("幂等命中（traceId）: traceId={}", traceId);
                ctx.setRequestId(record.getRequestId());
                return hitAndLog(ctx, record, resultType, traceId);
            }
        }

        // 3c. 最后按 requestId 查
        if (requestId != null && !requestId.isEmpty()) {
            ctx.setRequestId(requestId);
            record = idempotentRecordMapper.findByRequestId(requestId);
            if (record != null) {
                log.info("幂等命中（requestId）: requestId={}", requestId);
                return hitAndLog(ctx, record, resultType, traceId);
            }
        }

        // ========== 4. 未命中幂等，准备 requestId ==========
        if (requestId != null && !requestId.isEmpty()) {
            ctx.setRequestId(requestId);
        } else {
            ctx.setRequestId(UUID.randomUUID().toString());
        }
        ctx.setHit(false);
        return ctx;
    }

    @Override
    public <T> IdempotentContext<T> preHandle(
            RequestWrapper<?> request,
            HttpServletResponse response,
            TypeReference<T> typeReference) {

        IdempotentContext<T> ctx = new IdempotentContext<>();

        // ========== 1. traceId ==========
        String traceId = request.getTraceId();
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        response.setHeader("X-Trace-Id", traceId);
        ctx.setTraceId(traceId);

        // ========== 2. payloadHash ==========
        String payloadHash = idempotentUtil.hash(request.getData());
        ctx.setPayloadHash(payloadHash);

        // ========== 3. 幂等判断 ==========
        IdempotentRecord record;
        String requestId = request.getRequestId();

        // 3a. payloadHash 优先
        record = idempotentRecordMapper.findByPayloadHash(payloadHash);
        if (record != null) {
            log.info("幂等命中（payloadHash）: payloadHash={}, traceId={}", payloadHash, traceId);
            ctx.setRequestId(record.getRequestId());
            return hitAndLog(ctx, record, typeReference, traceId);
        }

        // 3b. traceId
        if (traceId != null && !traceId.isEmpty()) {
            record = idempotentRecordMapper.findByTraceId(traceId);
            if (record != null) {
                log.info("幂等命中（traceId）: traceId={}", traceId);
                ctx.setRequestId(record.getRequestId());
                return hitAndLog(ctx, record, typeReference, traceId);
            }
        }

        // 3c. requestId
        if (requestId != null && !requestId.isEmpty()) {
            ctx.setRequestId(requestId);
            record = idempotentRecordMapper.findByRequestId(requestId);
            if (record != null) {
                log.info("幂等命中（requestId）: requestId={}", requestId);
                return hitAndLog(ctx, record, typeReference, traceId);
            }
        }

        // ========== 4. 未命中 ==========
        if (requestId != null && !requestId.isEmpty()) {
            ctx.setRequestId(requestId);
        } else {
            ctx.setRequestId(UUID.randomUUID().toString());
        }
        ctx.setHit(false);
        return ctx;
    }

    @Override
    public IdempotentContext<Object> preHandleSimple(
            Object payload,
            HttpServletResponse response) {

        IdempotentContext<Object> ctx = new IdempotentContext<>();

        // 1. traceId
        String traceId = UUID.randomUUID().toString();
        response.setHeader("X-Trace-Id", traceId);
        ctx.setTraceId(traceId);

        // 2. payloadHash
        String payloadHash = idempotentUtil.hash(payload);
        ctx.setPayloadHash(payloadHash);

        // 3. 按payloadHash查幂等
        IdempotentRecord record = idempotentRecordMapper.findByPayloadHash(payloadHash);
        if (record != null) {
            log.info("幂等命中（payloadHash）: payloadHash={}, traceId={}", payloadHash, traceId);
            ctx.setRequestId(record.getRequestId());
            ctx.setHit(true);
            try {
                Object data = MAPPER.readValue(record.getResultJson(), Object.class);
                ctx.setResult(Result.success(data, traceId));
                log.info("重复请求-幂等命中: traceId={}, requestId={}, payloadHash={}",
                        traceId, record.getRequestId(), ctx.getPayloadHash());
            } catch (Exception e) {
                log.error("幂等结果反序列化失败: {}", e.getMessage());
                ctx.setResult(Result.fail(BizCodeEnum.SYSTEM_ERROR,
                        "幂等结果反序列化失败", traceId));
            }
            return ctx;
        }

        // 4. 未命中
        ctx.setRequestId(UUID.randomUUID().toString());
        ctx.setHit(false);
        return ctx;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public <T> Result<T> postHandle(IdempotentContext<T> ctx, T result, String message) {
        try {
            IdempotentRecord record = new IdempotentRecord();
            record.setTraceId(ctx.getTraceId());
            record.setRequestId(ctx.getRequestId());
            record.setPayloadHash(ctx.getPayloadHash());
            record.setResultJson(MAPPER.writeValueAsString(result));
            record.setCreatedTime(LocalDateTime.now());
            record.setExpireTime(LocalDateTime.now().plusDays(7));

            idempotentRecordMapper.insert(record);
        } catch (Exception e) {
            log.error("保存幂等记录失败: {}", e.getMessage());
            throw new RuntimeException("保存幂等记录失败", e);
        }

        return Result.success(result, ctx.getTraceId());
    }

    // ==================== 私有方法 ====================

    /**
     * 幂等命中处理（Class反序列化），并记录日志
     */
    private <T> IdempotentContext<T> hitAndLog(IdempotentContext<T> ctx,
                                                IdempotentRecord record,
                                                Class<T> resultType,
                                                String traceId) {
        // payloadHash不一致 → 幂等冲突
        if (!record.getPayloadHash().equals(ctx.getPayloadHash())) {
            log.warn("幂等冲突: traceId={}, requestId={}, 已存hash={}, 当前hash={}",
                    traceId, record.getRequestId(), record.getPayloadHash(), ctx.getPayloadHash());
            ctx.setHit(true);
            ctx.setResult(Result.fail(BizCodeEnum.IDEMPOTENT_CONFLICT,
                    "幂等冲突：相同标识但请求体不一致", traceId));
            return ctx;
        }

        try {
            T data = MAPPER.readValue(record.getResultJson(), resultType);
            ctx.setHit(true);
            ctx.setResult(Result.success(data, traceId));
            log.info("重复请求-幂等命中: traceId={}, requestId={}, payloadHash={}",
                    traceId, record.getRequestId(), ctx.getPayloadHash());
            return ctx;
        } catch (Exception e) {
            log.error("幂等结果反序列化失败: {}", e.getMessage());
            ctx.setHit(true);
            ctx.setResult(Result.fail(BizCodeEnum.SYSTEM_ERROR,
                    "幂等结果反序列化失败", traceId));
            return ctx;
        }
    }

    /**
     * 幂等命中处理（TypeReference泛型反序列化），并记录日志
     */
    private <T> IdempotentContext<T> hitAndLog(IdempotentContext<T> ctx,
                                                IdempotentRecord record,
                                                TypeReference<T> typeReference,
                                                String traceId) {
        if (!record.getPayloadHash().equals(ctx.getPayloadHash())) {
            log.warn("幂等冲突: traceId={}, requestId={}, 已存hash={}, 当前hash={}",
                    traceId, record.getRequestId(), record.getPayloadHash(), ctx.getPayloadHash());
            ctx.setHit(true);
            ctx.setResult(Result.fail(BizCodeEnum.IDEMPOTENT_CONFLICT,
                    "幂等冲突：相同标识但请求体不一致", traceId));
            return ctx;
        }

        try {
            T data = MAPPER.readValue(record.getResultJson(), typeReference);
            ctx.setHit(true);
            ctx.setResult(Result.success(data, traceId));
            log.info("重复请求-幂等命中: traceId={}, requestId={}, payloadHash={}",
                    traceId, record.getRequestId(), ctx.getPayloadHash());
            return ctx;
        } catch (Exception e) {
            log.error("幂等结果反序列化失败: {}", e.getMessage());
            ctx.setHit(true);
            ctx.setResult(Result.fail(BizCodeEnum.SYSTEM_ERROR,
                    "幂等结果反序列化失败", traceId));
            return ctx;
        }
    }
}
