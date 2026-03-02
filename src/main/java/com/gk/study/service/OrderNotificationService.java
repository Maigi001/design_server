package com.gk.study.service;

import com.gk.study.entity.OrderNotification;

import java.util.List;

/**
 * 订单通知服务接口
 */
public interface OrderNotificationService {

    /**
     * 创建订单通知
     */
    void createNotification(OrderNotification notification);

    /**
     * 获取家政人员的所有通知
     */
    List<OrderNotification> getNotificationsByServiceUserId(Long serviceUserId);

    /**
     * 获取家政人员的未读通知
     */
    List<OrderNotification> getUnreadNotifications(Long serviceUserId);

    /**
     * 获取未读通知数量
     */
    int getUnreadCount(Long serviceUserId);

    /**
     * 标记为已读
     */
    void markAsRead(Long id);

    /**
     * 全部标记为已读
     */
    void markAllAsRead(Long serviceUserId);

    /**
     * 删除通知
     */
    void deleteNotifications(String ids);
}
