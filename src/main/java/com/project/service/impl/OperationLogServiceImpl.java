package com.project.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.project.entity.Log;
import com.project.mapper.LogMapper;
import com.project.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现
 * <p>
 * 异步写入操作日志到数据库，避免影响主业务流程性能。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private LogMapper logMapper;

    @Override
    @Async  // 异步执行，不阻塞主业务
    public void save(Log operationLog) {
        try {
            logMapper.insertLog(operationLog);
        } catch (Exception e) {
            log.error("保存操作日志失败: {}", e.getMessage(), e);
        }
    }
}
