package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.Order;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final static Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    OrderService service;

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(){
        List<Order> list =  service.getOrderList();

        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }

    // 用户订单
    @RequestMapping(value = "/userOrderList", method = RequestMethod.GET)
    public APIResponse userOrderList(String userId, String status){
        List<Order> list =  service.getUserOrderList(userId, status);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @Transactional
    public APIResponse create(Order order) throws IOException {
        service.createOrder(order);
        return new APIResponse(ResponeCode.SUCCESS, "创建成功");
    }

    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public APIResponse delete(String ids){
        System.out.println("ids===" + ids);
        // 批量删除
        String[] arr = ids.split(",");
        for (String id : arr) {
            service.deleteOrder(id);
        }
        return new APIResponse(ResponeCode.SUCCESS, "删除成功");
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @Transactional
    public APIResponse update(String userId, String id, String count, String serviceStatus) throws IOException {
        try {
            // 根据serviceStatus判断是支付还是取消
            if ("1".equals(serviceStatus)) {
                // 支付成功,创建已支付订单并更新服务状态为服务中
                service.createPaidOrder(userId, id, count);
                return new APIResponse(ResponeCode.SUCCESS, "支付成功");
            } else if ("0".equals(serviceStatus)) {
                // 取消订单,恢复服务状态为空闲
                service.cancelOrderAndRestoreService(userId, id);
                return new APIResponse(ResponeCode.SUCCESS, "取消成功");
            } else {
                return new APIResponse(ResponeCode.FAIL, "无效的服务状态参数");
            }
        } catch (Exception e) {
            logger.error("订单操作失败: " + e.getMessage());
            return new APIResponse(ResponeCode.FAIL, e.getMessage());
        }
    }

    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/cancelOrder", method = RequestMethod.POST)
    @Transactional
    public APIResponse cancelOrder(Long id) throws IOException {
        Order order = new Order();
        order.setId(id);
        order.setStatus("7"); // 7=取消
        service.updateOrder(order);
        return new APIResponse(ResponeCode.SUCCESS, "取消成功");
    }

    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/cancelUserOrder", method = RequestMethod.POST)
    @Transactional
    public APIResponse cancelUserOrder(Long id) throws IOException {
        Order order = new Order();
        order.setId(id);
        order.setStatus("7"); // 7=取消
        service.updateOrder(order);
        return new APIResponse(ResponeCode.SUCCESS, "取消成功");
    }
    
    /**
     * 更新订单与家政服务状态的关联接口
     * 用于支付创建订单或取消订单,同时更新家政服务状态
     * @param userId 用户ID
     * @param id 服务ID(thingId)
     * @param count 数量
     * @param status 订单状态: 0-已取消, 1-待支付, 2-已支付
     * @param serviceStatus 服务状态: 0-空闲, 1-服务中
     */
    @RequestMapping(value = "/updateOrderAndService", method = RequestMethod.POST)
    public APIResponse updateOrderAndService(String userId, String id, String count, String status, String serviceStatus) {
        try {
            if ("1".equals(serviceStatus)) {
                // 支付成功,创建已支付订单并更新服务状态为服务中
                service.createPaidOrderWithStatus(userId, id, count, status);
                return new APIResponse(ResponeCode.SUCCESS, "预约成功");
            } else if ("0".equals(serviceStatus)) {
                // 取消订单,恢复服务状态为空闲
                service.cancelOrderAndRestoreServiceWithStatus(userId, id, status);
                return new APIResponse(ResponeCode.SUCCESS, "取消成功");
            } else {
                return new APIResponse(ResponeCode.FAIL, "无效的服务状态参数");
            }
        } catch (Exception e) {
            logger.error("订单操作失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, e.getMessage());
        }
    }

}
