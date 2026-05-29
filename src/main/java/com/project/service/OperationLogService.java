package com.project.service;

import com.project.entity.Log;

/**
 * 操作日志服务接口
 * <p>
 * 提供操作日志的存储功能。
 * 业务层可手动调用 {@link #save(Log)} 记录自定义操作日志。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public interface OperationLogService {

    /**
     * 保存操作日志
     * <p>
     * 直接接收组装好的Log对象，异步写入数据库。
     * 适合业务层手动记录不符合切面规则的日志（如登录日志）。
     *
     * @param log 操作日志对象
     */
    void save(Log log);
}
