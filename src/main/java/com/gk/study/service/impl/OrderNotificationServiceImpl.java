package com.gk.study.service.impl;

import com.gk.study.entity.OrderNotification;
import com.gk.study.mapper.OrderNotificationMapper;
import com.gk.study.service.OrderNotificationService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 订单通知服务实现类
 */
@Service
public class OrderNotificationServiceImpl implements OrderNotificationService {

    @Resource
    private OrderNotificationMapper notificationMapper;

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 创建订单通知
     */
    @Override
    public void createNotification(OrderNotification notification) {
        notification.setStatus("未读");
        notification.setCreateTime(LocalDateTime.now().format(formatter));
        notificationMapper.insert(notification);
    }

    /**
     * 获取家政人员的所有通知
     */
    @Override
    public List<OrderNotification> getNotificationsByServiceUserId(Long serviceUserId) {
        return notificationMapper.selectByServiceUserId(serviceUserId);
    }

    /**
     * 获取家政人员的未读通知
     */
    @Override
    public List<OrderNotification> getUnreadNotifications(Long serviceUserId) {
        return notificationMapper.selectUnreadByServiceUserId(serviceUserId);
    }

    /**
     * 获取未读通知数量
     */
    @Override
    public int getUnreadCount(Long serviceUserId) {
        return notificationMapper.countUnreadByServiceUserId(serviceUserId);
    }

    /**
     * 标记为已读
     */
    @Override
    public void markAsRead(Long id) {
        String readTime = LocalDateTime.now().format(formatter);
        notificationMapper.markAsRead(id, readTime);
    }

    /**
     * 全部标记为已读
     */
    @Override
    public void markAllAsRead(Long serviceUserId) {
        String readTime = LocalDateTime.now().format(formatter);
        notificationMapper.markAllAsRead(serviceUserId, readTime);
    }

    /**
     * 删除通知
     */
    @Override
    public void deleteNotifications(String ids) {
        notificationMapper.deleteByIds(ids);
    }
}
