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
        
        // 获取新创建的订单ID
        Long orderId = order.getId();
        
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
        
        // 返回成功信息，包含新创建的订单ID
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("orderId", orderId);
        result.put("message", "创建成功");
        
        return new APIResponse(ResponeCode.SUCCESS, "创建成功", result);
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
    
    /**
     * 确认订单完成
     * 用户在已支付订单服务完成后，进行订单确认操作
     * 确认后系统会：
     * 1. 更新对应家政服务的service_status为0（空闲状态）
     * 2. 记录订单完成时间
     * 3. 可选：保存用户评价信息
     */
    @Access(level = AccessLevel.LOGIN)
    @RequestMapping(value = "/confirmOrderComplete", method = RequestMethod.POST)
    @Transactional
    public APIResponse confirmOrderComplete(Long orderId, Long userId, Long thingId, Integer rating, String comment) {
        try {
            logger.info("开始确认订单完成 - 订单ID: {}, 用户ID: {}, 家政服务ID: {}", orderId, userId, thingId);
            
            // 调用服务层方法确认订单完成
            service.confirmOrderComplete(orderId, userId, thingId, rating, comment);
            
            return new APIResponse(ResponeCode.SUCCESS, "订单确认成功");
        } catch (RuntimeException e) {
            logger.error("订单确认失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, e.getMessage());
        } catch (Exception e) {
            logger.error("订单确认失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, "订单确认失败，请稍后重试");
        }
    }
    
    /**
     * 订单支付接口
     * 专门用于处理订单支付场景：在新建订单后，用户支付时更新订单信息
     * 业务流程：
     * 1. 新建订单时创建未支付订单（status=1）
     * 2. 支付时传入订单ID和需要更新的参数
     * 3. 更新订单信息并设置为已支付状态（status=2）
     * 
     * @param id 订单ID（必填）
     * @param userId 用户ID
     * @param thingId 家政服务ID
     * @param status 订单状态（支付后通常设置为2-已支付）
     * @param serviceStatus 服务状态
     * @param count 数量
     * @param amount 订单金额
     * @param receiverAddress 收货地址
     * @param receiverName 收货人姓名
     * @param receiverPhone 收货人电话
     * @param appointmentTime 上门时间
     * @param remark 备注
     */
    @RequestMapping(value = "/pay", method = RequestMethod.POST)
    @Transactional
    public APIResponse pay(Long id, String userId, String thingId, String status, String serviceStatus,
                          String count, String amount, String receiverAddress, String receiverName,
                          String receiverPhone, String appointmentTime, String remark) {
        try {
            // 检查订单ID是否存在
            if (id == null) {
                return new APIResponse(ResponeCode.FAIL, "订单ID不能为空");
            }
            
            logger.info("开始处理订单支付 - 订单ID: {}, 用户ID: {}, 状态: {}, 服务状态: {}", 
                       id, userId, status, serviceStatus);
            
            // 查询订单是否存在
            Order existingOrder = service.getOrderDetail(id);
            if (existingOrder == null) {
                return new APIResponse(ResponeCode.FAIL, "订单不存在");
            }
            
            // 检查订单状态是否允许支付（只有未支付状态的订单才能支付）
            if (!"1".equals(existingOrder.getStatus())) {
                String statusMsg = "2".equals(existingOrder.getStatus()) ? "订单已支付" :
                                 "3".equals(existingOrder.getStatus()) ? "订单已取消" :
                                 "4".equals(existingOrder.getStatus()) ? "订单已超时取消" :
                                 "5".equals(existingOrder.getStatus()) ? "订单已完成" : "订单状态异常";
                return new APIResponse(ResponeCode.FAIL, statusMsg + "，无法支付");
            }
            
            // 构建更新对象
            Order order = new Order();
            order.setId(id);
            
            // 设置支付时间
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String payTime = sdf.format(new java.util.Date());
            
            // 更新所有传入的字段
            if (userId != null) {
                order.setUserId(userId);
            }
            if (thingId != null) {
                order.setThingId(thingId);
            }
            if (status != null) {
                order.setStatus(status);
            } else {
                // 如果没有传入status，默认设置为已支付
                order.setStatus("2");
            }
            if (count != null) {
                order.setCount(count);
            }
            if (amount != null) {
                order.setAmount(amount);
            }
            if (receiverAddress != null) {
                order.setReceiverAddress(receiverAddress);
            }
            if (receiverName != null) {
                order.setReceiverName(receiverName);
            }
            if (receiverPhone != null) {
                order.setReceiverPhone(receiverPhone);
            }
            if (appointmentTime != null) {
                order.setAppointmentTime(appointmentTime);
            }
            if (remark != null) {
                order.setRemark(remark);
            }
            
            // 更新订单信息
            service.updateOrder(order);
            
            // 如果传入了serviceStatus参数，需要更新家政服务状态
            if (serviceStatus != null && "1".equals(serviceStatus)) {
                // 获取家政服务ID（优先使用传入的thingId，否则使用订单中的thingId）
                String serviceId = thingId != null ? thingId : existingOrder.getThingId();
                if (serviceId != null) {
                    try {
                        // 更新家政服务状态为服务中
                        Thing thing = thingService.getThingById(serviceId);
                        if (thing != null) {
                            thing.setServiceStatus("1"); // 1-服务中
                            thingService.updateThing(thing);
                            logger.info("已更新家政服务状态为服务中 - 服务ID: {}", serviceId);
                        }
                    } catch (Exception e) {
                        logger.error("更新家政服务状态失败: " + e.getMessage(), e);
                        // 服务状态更新失败不影响订单支付
                    }
                }
            }
            
            logger.info("订单支付成功 - 订单ID: {}, 支付时间: {}", id, payTime);
            
            return new APIResponse(ResponeCode.SUCCESS, "支付成功");
            
        } catch (Exception e) {
            logger.error("订单支付失败: " + e.getMessage(), e);
            return new APIResponse(ResponeCode.FAIL, "支付失败: " + e.getMessage());
        }
    }

}
