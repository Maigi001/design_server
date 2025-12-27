package com.gk.study.service;

import com.gk.study.entity.ThingOperationLog;

import java.util.List;

/**
 * 家政服务操作日志Service
 */
public interface ThingOperationLogService {
    
    /**
     * 记录操作日志(异步)
     */
    void logAsync(Long thingId, String thingTitle, String operationType,
                  String operationDesc, Object beforeData, Object afterData, String remark);
    
    /**
     * 查询日志列表
     */
    List<ThingOperationLog> getThingLogList();
    
    /**
     * 创建日志(同步,用于测试)
     */
    void createThingLog(ThingOperationLog log);
    
    /**
     * 删除日志
     */
    void deleteThingLog(String id);
}
