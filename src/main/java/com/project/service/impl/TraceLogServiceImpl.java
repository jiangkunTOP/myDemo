package com.project.service.impl;

import com.project.entity.TraceLog;
import com.project.mapper.TraceLogMapper;
import com.project.service.TraceLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 链路追踪服务实现
 * <p>
 * 异步写入链路追踪记录，不阻塞主业务流程。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@Service
public class TraceLogServiceImpl implements TraceLogService {

    @Autowired
    private TraceLogMapper traceLogMapper;

    @Override
    @Async  // 异步执行，不阻塞主业务
    public void saveAsync(TraceLog traceLog) {
        try {
            traceLogMapper.insert(traceLog);
        } catch (Exception e) {
            log.error("保存链路追踪记录失败: {}", e.getMessage());
        }
    }
}
