package com.gk.study.service;


import com.gk.study.entity.Order;

import java.util.List;

public interface OrderService {
    List<Order> getOrderList();
    void createOrder(Order order);
    void deleteOrder(String id);

    void updateOrder(Order order);

    List<Order> getUserOrderList(String userId, String status);
    
    /**
     * 创建已支付订单并更新服务状态
     */
    void createPaidOrder(String userId, String thingId, String count);
    
    /**
     * 取消订单并恢复服务状态
     */
    void cancelOrderAndRestoreService(String userId, String thingId);
    
    /**
     * 创建订单并更新服务状态(支持自定义订单状态)
     */
    void createPaidOrderWithStatus(String userId, String thingId, String count, String status);
    
    /**
     * 取消订单并恢复服务状态(支持自定义订单状态)
     */
    void cancelOrderAndRestoreServiceWithStatus(String userId, String thingId, String status);
}
