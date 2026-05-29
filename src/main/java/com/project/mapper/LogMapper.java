package com.project.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.project.entity.Log;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 操作日志 Mapper
 * <p>
 * 提供日志记录的持久化操作。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Mapper
public interface LogMapper extends BaseMapper<Log> {

    /**
     * 插入操作日志
     *
     * @param log 日志对象
     */
    void insertLog(@Param("log") Log log);
}
