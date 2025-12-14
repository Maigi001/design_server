package com.gk.study.service;

import com.gk.study.entity.LevelApplication;

import java.util.List;

public interface LevelApplicationService {
    
    /**
     * 获取所有晋级申请列表
     */
    List<LevelApplication> getList();
    
    /**
     * 根据状态获取晋级申请列表
     */
    List<LevelApplication> getListByStatus(String status);
    
    /**
     * 根据用户ID获取晋级申请列表
     */
    List<LevelApplication> getListByUserId(String userId);
    
    /**
     * 创建晋级申请
     */
    void createApplication(LevelApplication application);
    
    /**
     * 审核晋级申请
     */
    void reviewApplication(Long id, String status, String reviewRemark, String reviewerId);
    
    /**
     * 删除晋级申请
     */
    void deleteApplication(String ids);
    
    /**
     * 获取家政服务的统计信息(用于晋级申请)
     */
    LevelApplication getThingStats(Long thingId);
}