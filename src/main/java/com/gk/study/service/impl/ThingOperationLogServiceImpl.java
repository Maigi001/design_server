package com.gk.study.service.impl;

import com.gk.study.entity.ThingOperationLog;
import com.gk.study.entity.User;
import com.gk.study.mapper.ThingOperationLogMapper;
import com.gk.study.service.ThingOperationLogService;
import com.gk.study.utils.HttpContextUtils;
import com.gk.study.utils.IpUtils;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 家政服务操作日志Service实现
 */
@Service
public class ThingOperationLogServiceImpl implements ThingOperationLogService {
    
    private static final Logger logger = LoggerFactory.getLogger(ThingOperationLogServiceImpl.class);
    
    @Autowired
    private ThingOperationLogMapper logMapper;
    
    private Gson gson = new Gson();
    
    /**
     * 异步记录操作日志
     */
    @Async
    @Override
    public void logAsync(Long thingId, String thingTitle, String operationType,
                         String operationDesc, Object beforeData, Object afterData, String remark) {
        try {
            ThingOperationLog log = new ThingOperationLog();
            log.setThingId(thingId);
            log.setThingTitle(thingTitle);
            log.setOperationType(operationType);
            log.setOperationDesc(operationDesc);
            
            // 获取当前时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String currentTime = sdf.format(new Date());
            log.setOperateTime(currentTime);
            log.setCreateTime(currentTime);
            
            // 获取当前操作人信息
            // 注意:异步方法中可能无法获取到HttpServletRequest和Session,这是正常的
            try {
                HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
                if (request != null) {
                    try {
                        // 从session或token中获取用户信息
                        User currentUser = (User) request.getSession().getAttribute("user");
                        if (currentUser != null && currentUser.getId() != null) {
                            // User的id是String类型,需要转换为Long
                            try {
                                log.setOperatorId(Long.parseLong(currentUser.getId()));
                            } catch (NumberFormatException e) {
                                log.setOperatorId(null);
                            }
                            log.setOperatorName(currentUser.getUsername());
                        }
                    } catch (Exception e) {
                        // Session获取失败,可能是异步导致的,不记录警告
                    }
                    
                    // 获取IP地址
                    try {
                        String ip = IpUtils.getIpAddr(request);
                        log.setOperateIp(ip);
                        // IP地址解析为地理位置(这里简化处理,实际项目可接入IP地址库)
                        log.setOperateLocation(ip);
                    } catch (Exception e) {
                        // IP获取失败不影响日志记录
                    }
                }
            } catch (Exception ex) {
                // 获取请求信息失败不影响日志记录,这在异步环境中是正常的
            }
            
            // 序列化数据快照为JSON
            if (beforeData != null) {
                log.setBeforeData(gson.toJson(beforeData));
            }
            if (afterData != null) {
                log.setAfterData(gson.toJson(afterData));
            }
            
            log.setRemark(remark);
            
            // 保存日志
            logMapper.insert(log);
        } catch (Exception e) {
            // 日志保存失败不影响主业务
            logger.error("保存操作日志失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 查询日志列表(按时间倒序)
     */
    @Override
    public List<ThingOperationLog> getThingLogList() {
        // 查询所有日志,按时间倒序
        List<ThingOperationLog> list = logMapper.selectLogList(
            null, null, null, null, null, null
        );
        return list;
    }
    
    /**
     * 创建日志(同步)
     */
    @Override
    public void createThingLog(ThingOperationLog log) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentTime = sdf.format(new Date());
        log.setOperateTime(currentTime);
        log.setCreateTime(currentTime);
        logMapper.insert(log);
    }
    
    /**
     * 删除日志
     */
    @Override
    public void deleteThingLog(String id) {
        logMapper.deleteById(id);
    }
}