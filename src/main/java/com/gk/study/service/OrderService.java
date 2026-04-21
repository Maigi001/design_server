package com.gk.study.service;


import com.gk.study.entity.Order;

import java.util.List;

public interface OrderService {
    List<Order> getOrderList();
    
    /**
     * 家政服务人员根据状态查询订单列表
     * @param status 订单状态：1-待服务，3-已完成
     * @return 订单列表
     */
    List<Order> getServiceUserOrderList(String status);
    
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
    
    /**
     * 检查并取消超时订单
     * @return 取消的订单数量
     */
    int checkAndCancelTimeoutOrders();
    
    /**
     * 获取异常订单统计数据
     */
    java.util.Map<String, Object> getAbnormalStatistics();
    
    /**
     * 根据订单类型查询订单列表
     * @param keyword 关键词
     * @param status 订单状态
     * @param orderType 订单类型: normal-正常订单, abnormal-异常订单
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    List<Order> getOrderListByType(String keyword, String status, String orderType, String startTime, String endTime);
    
    /**
     * 获取订单详情(包含超时信息)
     */
    Order getOrderDetail(Long id);
    
    /**
     * 确认订单完成
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param thingId 家政服务ID
     * @param rating 评分（1-5）
     * @param comment 评论内容
     */
    void confirmOrderComplete(Long orderId, Long userId, Long thingId, Integer rating, String comment);
}
