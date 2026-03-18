package com.gk.study.task;

import com.gk.study.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单超时检查定时任务
 * 每5分钟执行一次，检查并取消超时订单
 */
@Component
public class OrderTimeoutCheckTask {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderTimeoutCheckTask.class);
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 定时检查超时订单
     * 执行频率：每5分钟执行一次
     * cron表达式：
     * 0 5 * * * ? 表示每5分钟的第0秒执行
     */


    @Scheduled(cron = "0 */5 * * * ?")
    public void checkTimeoutOrders() {
        logger.info("开始执行订单超时检查任务...");
        
        try {
            int canceledCount = orderService.checkAndCancelTimeoutOrders();
            
            if (canceledCount > 0) {
                logger.info("订单超时检查任务完成，共取消{}个超时订单", canceledCount);
            } else {
                logger.info("订单超时检查任务完成，无超时订单");
            }
        } catch (Exception e) {
            logger.error("订单超时检查任务执行失败: {}", e.getMessage(), e);
        }
    }
}
