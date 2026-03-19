package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.Order;
import com.gk.study.entity.OrderNotification;
import com.gk.study.entity.Thing;
import com.gk.study.entity.User;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.OrderNotificationService;
import com.gk.study.service.OrderService;
import com.gk.study.service.ThingService;
import com.gk.study.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final static Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    OrderService service;
    
    @Resource
    private ThingService thingService;
    
    @Resource
    private UserService userService;
    
    @Resource
    private OrderNotificationService notificationService;

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(String status, String serviceUser){
        List<Order> list;
        
        // 判断是否为家政服务人员查询
        if ("true".equals(serviceUser)) {
            // 家政服务人员查询：根据status筛选订单
            list = service.getServiceUserOrderList(status);
        } else {
            // 普通管理员查询：获取所有订单
            list = service.getOrderList();
        }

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
        // 创建订单
        service.createOrder(order);
        
        // 获取家政服务信息
        Thing thing = thingService.getThingById(order.getThingId());
        
        // 如果家政服务关联了服务人员，创建通知
        if (thing != null && thing.getServiceUserId() != null) {
            try {
                // 设置订单的家政服务人员信息
                order.setServiceUserId(thing.getServiceUserId());
                order.setServiceUsername(thing.getServiceUsername());
                service.updateOrder(order);
                
                // 创建订单通知
                OrderNotification notification = new OrderNotification();
                notification.setOrderId(order.getId());
                notification.setServiceUserId(thing.getServiceUserId());
                notification.setCustomerUserId(Long.parseLong(order.getUserId()));
                notification.setThingId(Long.parseLong(order.getThingId()));
                notification.setThingTitle(thing.getTitle());
                notification.setNotificationType("新订单");
                
                // 获取客户信息
                User customer = userService.getUserDetail(order.getUserId());
                if (customer != null) {
                    notification.setCustomerName(customer.getNickname() != null ? customer.getNickname() : customer.getUsername());
                    notification.setCustomerMobile(customer.getMobile());
                }
                
                // 设置订单相关信息
                notification.setOrderTime(order.getOrderTime());
                notification.setCustomerAddress(order.getReceiverAddress());
                notification.setAppointmentTime(order.getAppointmentTime()); // 上门时间
                notification.setRemark(order.getRemark()); // 订单备注
                
                // 如果客户信息中没有手机号，使用订单中的收货人手机号
                if (customer != null && customer.getMobile() != null) {
                    notification.setCustomerMobile(customer.getMobile());
                } else {
                    notification.setCustomerMobile(order.getReceiverPhone());
                }
                
                notification.setContent(
                    String.format("您有新的预约订单！客户：%s，服务：%s，时间：%s",
                        customer != null ? (customer.getNickname() != null ? customer.getNickname() : customer.getUsername()) : "未知",
                        thing.getTitle(),
                        order.getOrderTime())
                );
                
                // 保存通知
                notificationService.createNotification(notification);
            } catch (Exception e) {
                logger.error("创建订单通知失败: " + e.getMessage(), e);
                // 通知创建失败不影响订单创建
            }
        }
        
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

    /**
     * 更新订单接口
     * 支持两种调用方式：
     * 1. 直接更新订单状态：传递id和status参数
     *    订单状态说明：
     *    - 1: 待支付
     *    - 2: 已支付
     *    - 3: 手动取消
     *    - 4: 超时取消
     *    - 5: 已完成（服务完成）
     * 2. 支付或取消订单（关联服务状态）：传递userId、id、count、serviceStatus参数
     */
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @Transactional
    public APIResponse update(String userId, Long id, String count, String status, String serviceStatus) throws IOException {
        try {
            // 方式1：如果传了status参数，说明是直接更新订单状态
            if (status != null && id != null) {
                Order order = new Order();
                order.setId(id);
                order.setStatus(status);
                
                // 如果是手动取消操作（status=3），设置取消相关信息
                if ("3".equals(status)) {
                    order.setCancelType("manual");
                    order.setCancelReason("管理员手动取消订单");
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    order.setCancelTime(sdf.format(new java.util.Date()));
                }
                // 如果是订单完成操作（status=5），可以记录完成时间
                else if ("5".equals(status)) {
                    order.setRemark("订单已完成");
                }
                
                service.updateOrder(order);
                
                // 根据状态返回不同的提示信息
                String message = "更新成功";
                if ("3".equals(status)) {
                    message = "订单已取消";
                } else if ("5".equals(status)) {
                    message = "订单已完成";
                }
                
                return new APIResponse(ResponeCode.SUCCESS, message);
            }
            // 方式2：如果传了serviceStatus参数，说明是支付或取消订单（关联服务状态）
            else if (serviceStatus != null) {
                if ("1".equals(serviceStatus)) {
                    // 支付成功,创建已支付订单并更新服务状态为服务中
                    service.createPaidOrder(userId, id.toString(), count);
                    return new APIResponse(ResponeCode.SUCCESS, "支付成功");
                } else if ("0".equals(serviceStatus)) {
                    // 取消订单,恢复服务状态为空闲
                    service.cancelOrderAndRestoreService(userId, id.toString());
                    return new APIResponse(ResponeCode.SUCCESS, "取消成功");
                } else {
                    return new APIResponse(ResponeCode.FAIL, "无效的服务状态参数");
                }
            } else {
                return new APIResponse(ResponeCode.FAIL, "缺少必要参数：需要传递status或serviceStatus参数");
            }
        } catch (Exception e) {
            logger.error("订单操作失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, e.getMessage());
        }
    }

    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/cancelOrder", method = RequestMethod.POST)
    @Transactional
    public APIResponse cancelOrder(Long id) throws IOException {
        Order order = new Order();
        order.setId(id);
        order.setStatus("3"); // 3=手动取消
        order.setCancelType("manual");
        order.setCancelReason("管理员手动取消订单");
        
        // 设置取消时间
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        order.setCancelTime(sdf.format(new java.util.Date()));
        
        service.updateOrder(order);
        return new APIResponse(ResponeCode.SUCCESS, "取消成功");
    }

    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/cancelUserOrder", method = RequestMethod.POST)
    @Transactional
    public APIResponse cancelUserOrder(String userId, Long orderId, String status) throws IOException {
        logger.info("开始取消订单，用户ID: {}, 订单ID: {}, 状态: {}", userId, orderId, status);
        
        // 使用orderId作为订单ID
        Long id = orderId;
        
        // 先获取订单信息
        List<Order> orderList = service.getOrderList();
        Order existingOrder = null;
        for (Order o : orderList) {
            if (o.getId().equals(id)) {
                existingOrder = o;
                break;
            }
        }
        
        if (existingOrder == null) {
            logger.error("订单不存在，订单ID: {}", id);
            return new APIResponse(ResponeCode.FAIL, "订单不存在");
        }
        
        logger.info("找到订单，当前状态: {}", existingOrder.getStatus());
        
        // 检查订单状态是否允许取消
        if ("3".equals(existingOrder.getStatus()) || "4".equals(existingOrder.getStatus())) {
            logger.warn("订单已取消，无需重复操作，订单ID: {}", id);
            return new APIResponse(ResponeCode.FAIL, "订单已取消");
        }
        
        // 更新订单状态为手动取消
        Order order = new Order();
        order.setId(id);
        order.setStatus("3"); // 3=手动取消
        order.setCancelType("manual");
        order.setCancelReason("用户手动取消订单");
        
        // 设置取消时间
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        order.setCancelTime(sdf.format(new java.util.Date()));
        
        logger.info("准备更新订单状态，订单ID: {}, 新状态: 3", id);
        
        try {
            service.updateOrder(order);
            logger.info("订单状态更新成功，订单ID: {}", id);
        } catch (Exception e) {
            logger.error("订单状态更新失败，订单ID: {}, 错误: {}", id, e.getMessage(), e);
            throw e;
        }
        
        // 如果订单关联了服务人员，发送取消通知
        if (existingOrder != null && existingOrder.getServiceUserId() != null) {
            try {
                // 获取家政服务信息
                Thing thing = thingService.getThingById(existingOrder.getThingId());
                
                OrderNotification notification = new OrderNotification();
                notification.setOrderId(id);
                notification.setServiceUserId(existingOrder.getServiceUserId());
                notification.setCustomerUserId(Long.parseLong(existingOrder.getUserId()));
                notification.setThingId(Long.parseLong(existingOrder.getThingId()));
                notification.setNotificationType("订单取消");
                
                // 同步订单信息到通知
                notification.setOrderTime(existingOrder.getOrderTime());
                notification.setCustomerAddress(existingOrder.getReceiverAddress());
                notification.setAppointmentTime(existingOrder.getAppointmentTime()); // 上门时间
                notification.setRemark(existingOrder.getRemark()); // 订单备注
                notification.setCustomerName(existingOrder.getReceiverName());
                notification.setCustomerMobile(existingOrder.getReceiverPhone());
                
                if (thing != null) {
                    notification.setThingTitle(thing.getTitle());
                    notification.setContent(
                        String.format("订单已被取消。订单号：%d，服务：%s",
                            id,
                            thing.getTitle())
                    );
                } else {
                    notification.setContent(String.format("订单已被取消。订单号：%d", id));
                }
                
                notificationService.createNotification(notification);
            } catch (Exception e) {
                logger.error("创建取消通知失败: " + e.getMessage(), e);
                // 通知创建失败不影响订单取消
            }
        }
        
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
    
    /**
     * 异常订单统计接口
     */
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/abnormalStatistics", method = RequestMethod.GET)
    public APIResponse getAbnormalStatistics() {
        try {
            java.util.Map<String, Object> statistics = service.getAbnormalStatistics();
            return new APIResponse(ResponeCode.SUCCESS, "查询成功", statistics);
        } catch (Exception e) {
            logger.error("获取异常订单统计失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, "获取统计数据失败");
        }
    }
    
    /**
     * 手动触发订单超时检查
     */
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/checkTimeout", method = RequestMethod.POST)
    public APIResponse checkTimeout() {
        try {
            int canceledCount = service.checkAndCancelTimeoutOrders();
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("canceledCount", canceledCount);
            result.put("message", "检查完成，共取消" + canceledCount + "个超时订单");
            
            return new APIResponse(ResponeCode.SUCCESS, "检查完成", result);
        } catch (Exception e) {
            logger.error("订单超时检查失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, "检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取订单详情（包含超时信息）
     */
    @RequestMapping(value = "/detail", method = RequestMethod.GET)
    public APIResponse getOrderDetail(Long id) {
        try {
            Order order = service.getOrderDetail(id);
            if (order == null) {
                return new APIResponse(ResponeCode.FAIL, "订单不存在");
            }
            return new APIResponse(ResponeCode.SUCCESS, "查询成功", order);
        } catch (Exception e) {
            logger.error("获取订单详情失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, "查询失败");
        }
    }
    
    /**
     * 根据订单类型查询订单列表（扩展）
     */
    @RequestMapping(value = "/listByType", method = RequestMethod.GET)
    public APIResponse listByType(String keyword, String status, String orderType, String startTime, String endTime) {
        try {
            List<Order> list = service.getOrderListByType(keyword, status, orderType, startTime, endTime);
            return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
        } catch (Exception e) {
            logger.error("查询订单列表失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, "查询失败");
        }
    }

}
