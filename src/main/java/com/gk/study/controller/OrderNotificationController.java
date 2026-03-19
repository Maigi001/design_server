package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.OrderNotification;
import com.gk.study.service.OrderNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 订单通知控制器
 */
@RestController
@RequestMapping("/orderNotification")
public class OrderNotificationController {

    private static final Logger logger = LoggerFactory.getLogger(OrderNotificationController.class);

    @Resource
    private OrderNotificationService notificationService;

    /**
     * 获取家政人员的通知列表
     * @param serviceUserId 家政人员ID（必填）
     */
    @GetMapping("/list")
    public APIResponse list(@RequestParam Long serviceUserId) {
        try {
            List<OrderNotification> list = notificationService.getNotificationsByServiceUserId(serviceUserId);
            return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
        } catch (Exception e) {
            logger.error("获取通知列表失败", e);
            return new APIResponse(ResponeCode.FAIL, "查询失败");
        }
    }

    /**
     * 获取未读通知
     */
    @GetMapping("/unread")
    public APIResponse unread(@RequestParam Long serviceUserId) {
        try {
            List<OrderNotification> list = notificationService.getUnreadNotifications(serviceUserId);
            return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
        } catch (Exception e) {
            logger.error("获取未读通知失败", e);
            return new APIResponse(ResponeCode.FAIL, "查询失败");
        }
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unreadCount")
    public APIResponse unreadCount(@RequestParam(required = false) Long serviceUserId) {
        try {
            if (serviceUserId == null) {
                return new APIResponse(ResponeCode.FAIL, "参数错误：serviceUserId不能为空");
            }
            int count = notificationService.getUnreadCount(serviceUserId);
            return new APIResponse(ResponeCode.SUCCESS, "查询成功", count);
        } catch (Exception e) {
            logger.error("获取未读通知数量失败", e);
            return new APIResponse(ResponeCode.FAIL, "查询失败");
        }
    }

    /**
     * 标记为已读
     */
    @PostMapping("/markRead")
    public APIResponse markRead(@RequestParam Long id) {
        try {
            notificationService.markAsRead(id);
            return new APIResponse(ResponeCode.SUCCESS, "操作成功");
        } catch (Exception e) {
            logger.error("标记已读失败", e);
            return new APIResponse(ResponeCode.FAIL, "操作失败");
        }
    }

    /**
     * 全部标记为已读
     */
    @PostMapping("/markAllRead")
    public APIResponse markAllRead(@RequestParam Long serviceUserId) {
        try {
            notificationService.markAllAsRead(serviceUserId);
            return new APIResponse(ResponeCode.SUCCESS, "操作成功");
        } catch (Exception e) {
            logger.error("全部标记已读失败", e);
            return new APIResponse(ResponeCode.FAIL, "操作失败");
        }
    }

    /**
     * 删除通知
     */
    @PostMapping("/delete")
    public APIResponse delete(@RequestParam String ids) {
        try {
            notificationService.deleteNotifications(ids);
            return new APIResponse(ResponeCode.SUCCESS, "删除成功");
        } catch (Exception e) {
            logger.error("删除通知失败", e);
            return new APIResponse(ResponeCode.FAIL, "删除失败");
        }
    }
}
