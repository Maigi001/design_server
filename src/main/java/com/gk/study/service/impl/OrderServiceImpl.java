package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.Order;
import com.gk.study.entity.OrderTimeoutLog;
import com.gk.study.entity.Thing;
import com.gk.study.service.OrderService;
import com.gk.study.mapper.OrderMapper;
import com.gk.study.mapper.OrderTimeoutLogMapper;
import com.gk.study.mapper.ThingMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);
    
    @Autowired
    OrderMapper mapper;
    
    @Autowired
    ThingMapper thingMapper;
    
    @Autowired
    OrderTimeoutLogMapper timeoutLogMapper;

    @Override
    @Transactional
    public List<Order> getServiceUserOrderList(String status) {
        List<Order> orders = mapper.getServiceUserOrderList(status);
        
        // 检查并自动更新超时订单状态
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        String nowStr = sdf.format(now);
        
        for (Order order : orders) {
            if ("1".equals(order.getStatus()) && order.getExpireTime() != null) {
                try {
                    Date expireTime = sdf.parse(order.getExpireTime());
                    if (now.after(expireTime)) {
                        // 订单已超时，自动更新状态为超时取消
                        order.setStatus("4");
                        order.setCancelTime(nowStr);
                        order.setCancelType("timeout");
                        order.setCancelReason("订单超时未支付，系统自动取消");
                        
                        // 更新数据库
                        mapper.updateById(order);
                        
                        // 记录超时日志
                        OrderTimeoutLog log = new OrderTimeoutLog();
                        log.setOrderId(order.getId());
                        log.setOrderNumber(order.getOrderNumber());
                        log.setUserId(order.getUserId());
                        log.setThingId(order.getThingId());
                        log.setCreateTime(order.getCreateTime());
                        log.setExpireTime(order.getExpireTime());
                        log.setCancelTime(nowStr);
                        
                        // 计算超时分钟数
                        long timeoutMillis = now.getTime() - expireTime.getTime();
                        int timeoutMinutes = (int) (timeoutMillis / 1000 / 60);
                        log.setTimeoutMinutes(timeoutMinutes);
                        log.setRemark("查询时自动取消超时订单");
                        
                        timeoutLogMapper.insert(log);
                        
                        logger.info("查询时发现超时订单并自动取消 - 订单ID: {}, 订单号: {}, 超时{}分钟", 
                            order.getId(), order.getOrderNumber(), timeoutMinutes);
                    }
                } catch (ParseException e) {
                    logger.error("解析过期时间失败: {}", e.getMessage());
                }
            }
        }
        
        return orders;
    }
    
    @Override
    @Transactional
    public List<Order> getOrderList() {
        List<Order> orders = mapper.getList();
        
        // 检查并自动更新超时订单状态
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        String nowStr = sdf.format(now);
        
        for (Order order : orders) {
            if ("1".equals(order.getStatus()) && order.getExpireTime() != null) {
                try {
                    Date expireTime = sdf.parse(order.getExpireTime());
                    if (now.after(expireTime)) {
                        // 订单已超时，自动更新状态为超时取消
                        order.setStatus("4");
                        order.setCancelTime(nowStr);
                        order.setCancelType("timeout");
                        order.setCancelReason("订单超时未支付，系统自动取消");
                        
                        // 更新数据库
                        mapper.updateById(order);
                        
                        // 记录超时日志
                        OrderTimeoutLog log = new OrderTimeoutLog();
                        log.setOrderId(order.getId());
                        log.setOrderNumber(order.getOrderNumber());
                        log.setUserId(order.getUserId());
                        log.setThingId(order.getThingId());
                        log.setCreateTime(order.getCreateTime());
                        log.setExpireTime(order.getExpireTime());
                        log.setCancelTime(nowStr);
                        
                        // 计算超时分钟数
                        long timeoutMillis = now.getTime() - expireTime.getTime();
                        int timeoutMinutes = (int) (timeoutMillis / 1000 / 60);
                        log.setTimeoutMinutes(timeoutMinutes);
                        log.setRemark("查询时自动取消超时订单");
                        
                        timeoutLogMapper.insert(log);
                        
                        logger.info("查询时发现超时订单并自动取消 - 订单ID: {}, 订单号: {}, 超时{}分钟", 
                            order.getId(), order.getOrderNumber(), timeoutMinutes);
                    }
                } catch (ParseException e) {
                    logger.error("解析过期时间失败: {}", e.getMessage());
                }
            }
        }
        
        return orders;
    }

    @Override
    public void createOrder(Order order) {
        long ct = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date(ct);
        
        order.setOrderTime(String.valueOf(ct));
        order.setOrderNumber(String.valueOf(ct));
        order.setStatus("1"); // 待支付
        order.setCreateTime(sdf.format(now)); // 设置创建时间
        
        // 设置过期时间为创建时间+30分钟
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.MINUTE, 30);
        order.setExpireTime(sdf.format(calendar.getTime()));
        
        mapper.insert(order);
    }

    @Override
    public void deleteOrder(String id) {
        mapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateOrder(Order order) {
        mapper.updateById(order);
    }

    @Override
    @Transactional
    public List<Order> getUserOrderList(String userId, String status) {
        List<Order> orders = mapper.getUserOrderList(userId, status);
        
        // 检查并自动更新超时订单状态
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        String nowStr = sdf.format(now);
        
        for (Order order : orders) {
            if ("1".equals(order.getStatus()) && order.getExpireTime() != null) {
                try {
                    Date expireTime = sdf.parse(order.getExpireTime());
                    if (now.after(expireTime)) {
                        // 订单已超时，自动更新状态为超时取消
                        order.setStatus("4");
                        order.setCancelTime(nowStr);
                        order.setCancelType("timeout");
                        order.setCancelReason("订单超时未支付，系统自动取消");
                        
                        // 更新数据库
                        mapper.updateById(order);
                        
                        // 记录超时日志
                        OrderTimeoutLog log = new OrderTimeoutLog();
                        log.setOrderId(order.getId());
                        log.setOrderNumber(order.getOrderNumber());
                        log.setUserId(order.getUserId());
                        log.setThingId(order.getThingId());
                        log.setCreateTime(order.getCreateTime());
                        log.setExpireTime(order.getExpireTime());
                        log.setCancelTime(nowStr);
                        
                        // 计算超时分钟数
                        long timeoutMillis = now.getTime() - expireTime.getTime();
                        int timeoutMinutes = (int) (timeoutMillis / 1000 / 60);
                        log.setTimeoutMinutes(timeoutMinutes);
                        log.setRemark("查询时自动取消超时订单");
                        
                        timeoutLogMapper.insert(log);
                        
                        logger.info("查询时发现超时订单并自动取消 - 订单ID: {}, 订单号: {}, 超时{}分钟", 
                            order.getId(), order.getOrderNumber(), timeoutMinutes);
                    }
                } catch (ParseException e) {
                    logger.error("解析过期时间失败: {}", e.getMessage());
                }
            }
        }
        
        return orders;
    }
    
    /**
     * 创建已支付订单并更新服务状态
     * 用于支付成功后的订单创建
     */
    @Override
    @Transactional
    public void createPaidOrder(String userId, String thingId, String count) {
        // 1. 检查服务是否可用
        Thing thing = thingMapper.selectById(Long.parseLong(thingId));
        if (thing == null) {
            throw new RuntimeException("服务不存在");
        }
        if ("1".equals(thing.getServiceStatus())) {
            throw new RuntimeException("该服务已被预约");
        }
        
        // 2. 创建订单,状态为已支付(2)
        Order order = new Order();
        order.setUserId(userId);
        order.setThingId(thingId);
        order.setCount(count);
        order.setStatus("2"); // 已支付
        
        long ct = System.currentTimeMillis();
        order.setOrderTime(String.valueOf(ct));
        order.setPayTime(String.valueOf(ct)); // 支付时间
        
        // 生成订单编号: 时间戳
        order.setOrderNumber(String.valueOf(ct));
        
        mapper.insert(order);
        
        // 3. 更新服务状态为服务中(1)
        thing.setServiceStatus("1");
        thingMapper.updateById(thing);
    }
    
    /**
     * 取消订单并恢复服务状态
     */
    @Override
    @Transactional
    public void cancelOrderAndRestoreService(String userId, String thingId) {
        // 1. 查找该用户对应服务的订单
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("thing_id", thingId);
        queryWrapper.orderByDesc("order_time");
        queryWrapper.last("LIMIT 1");
        
        Order order = mapper.selectOne(queryWrapper);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 2. 检查订单状态是否允许取消
        if ("0".equals(order.getStatus())) {
            throw new RuntimeException("订单已取消,无需重复操作");
        }
        
        // 3. 更新订单状态为已取消(0)
        order.setStatus("0");
        mapper.updateById(order);
        
        // 4. 恢复服务状态为空闲(0)
        Thing thing = thingMapper.selectById(Long.parseLong(thingId));
        if (thing != null) {
            thing.setServiceStatus("0");
            thingMapper.updateById(thing);
        }
    }
    
    /**
     * 创建订单并更新服务状态(支持自定义订单状态)
     */
    @Override
    @Transactional
    public void createPaidOrderWithStatus(String userId, String thingId, String count, String status) {
        // 1. 检查服务是否可用
        Thing thing = thingMapper.selectById(Long.parseLong(thingId));
        if (thing == null) {
            throw new RuntimeException("服务不存在");
        }
        if ("1".equals(thing.getServiceStatus())) {
            throw new RuntimeException("该服务已被预约");
        }
        
        // 2. 创建订单,使用传入的status参数
        Order order = new Order();
        order.setUserId(userId);
        order.setThingId(thingId);
        order.setCount(count);
        order.setStatus(status != null ? status : "2"); // 使用传入的status,默认为"2"
        
        long ct = System.currentTimeMillis();
        order.setOrderTime(String.valueOf(ct));
        
        // 如果是已支付状态,记录支付时间
        if ("2".equals(status)) {
            order.setPayTime(String.valueOf(ct));
        }
        
        // 生成订单编号: 时间戳
        order.setOrderNumber(String.valueOf(ct));
        
        mapper.insert(order);
        
        // 3. 更新服务状态为服务中(1)
        thing.setServiceStatus("1");
        thingMapper.updateById(thing);
    }
    
    /**
     * 取消订单并恢复服务状态(支持自定义订单状态)
     */
    @Override
    @Transactional
    public void cancelOrderAndRestoreServiceWithStatus(String userId, String thingId, String status) {
        // 1. 查找该用户对应服务的订单
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("thing_id", thingId);
        queryWrapper.orderByDesc("order_time");
        queryWrapper.last("LIMIT 1");
        
        Order order = mapper.selectOne(queryWrapper);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 2. 检查订单状态是否允许取消
        if ("0".equals(order.getStatus())) {
            throw new RuntimeException("订单已取消,无需重复操作");
        }
        
        // 3. 更新订单状态为传入的status(通常为"0"已取消)
        order.setStatus(status != null ? status : "0");
        mapper.updateById(order);
        
        // 4. 恢复服务状态为空闲(0)
        Thing thing = thingMapper.selectById(Long.parseLong(thingId));
        if (thing != null) {
            thing.setServiceStatus("0");
            thingMapper.updateById(thing);
        }
    }
    
    /**
     * 检查并取消超时订单
     */
    @Override
    @Transactional
    public int checkAndCancelTimeoutOrders() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        String nowStr = sdf.format(now);
        
        // 查询所有待支付订单
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "1"); // 待支付
        queryWrapper.isNotNull("expire_time");
        List<Order> pendingOrders = mapper.selectList(queryWrapper);
        
        int canceledCount = 0;
        
        for (Order order : pendingOrders) {
            try {
                // 检查是否超时
                if (order.getExpireTime() != null) {
                    Date expireTime = sdf.parse(order.getExpireTime());
                    if (now.after(expireTime)) {
                        // 订单超时，执行取消
                        order.setStatus("4"); // 超时取消
                        order.setCancelTime(nowStr);
                        order.setCancelType("timeout");
                        order.setCancelReason("订单超时未支付，系统自动取消");
                        
                        mapper.updateById(order);
                        canceledCount++;
                        
                        // 记录超时日志
                        OrderTimeoutLog log = new OrderTimeoutLog();
                        log.setOrderId(order.getId());
                        log.setOrderNumber(order.getOrderNumber());
                        log.setUserId(order.getUserId());
                        log.setThingId(order.getThingId());
                        log.setCreateTime(order.getCreateTime());
                        log.setExpireTime(order.getExpireTime());
                        log.setCancelTime(nowStr);
                        
                        // 计算超时分钟数
                        long timeoutMillis = now.getTime() - expireTime.getTime();
                        int timeoutMinutes = (int) (timeoutMillis / 1000 / 60);
                        log.setTimeoutMinutes(timeoutMinutes);
                        log.setRemark("系统自动取消超时订单");
                        
                        timeoutLogMapper.insert(log);
                        
                        logger.info("订单超时自动取消 - 订单ID: {}, 订单号: {}, 用户ID: {}, 超时{}分钟", 
                            order.getId(), order.getOrderNumber(), order.getUserId(), timeoutMinutes);
                    }
                }
            } catch (ParseException e) {
                logger.error("解析订单过期时间失败 - 订单ID: {}, 错误: {}", order.getId(), e.getMessage());
            }
        }
        
        logger.info("订单超时检查完成，共取消{}个订单", canceledCount);
        return canceledCount;
    }
    
    /**
     * 获取异常订单统计数据
     */
    @Override
    public Map<String, Object> getAbnormalStatistics() {
        Map<String, Object> result = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());
        
        // 统计异常订单总数（status=3或4）
        QueryWrapper<Order> abnormalWrapper = new QueryWrapper<>();
        abnormalWrapper.in("status", "3", "4");
        long totalAbnormal = mapper.selectCount(abnormalWrapper);
        
        // 统计手动取消订单数（status=3）
        QueryWrapper<Order> manualWrapper = new QueryWrapper<>();
        manualWrapper.eq("status", "3");
        long manualCancel = mapper.selectCount(manualWrapper);
        
        // 统计超时取消订单数（status=4）
        QueryWrapper<Order> timeoutWrapper = new QueryWrapper<>();
        timeoutWrapper.eq("status", "4");
        long timeoutCancel = mapper.selectCount(timeoutWrapper);
        
        // 统计今日异常订单数
        QueryWrapper<Order> todayAbnormalWrapper = new QueryWrapper<>();
        todayAbnormalWrapper.in("status", "3", "4");
        todayAbnormalWrapper.likeRight("cancel_time", today);
        long todayAbnormal = mapper.selectCount(todayAbnormalWrapper);
        
        // 统计今日超时取消订单数
        QueryWrapper<Order> todayTimeoutWrapper = new QueryWrapper<>();
        todayTimeoutWrapper.eq("status", "4");
        todayTimeoutWrapper.likeRight("cancel_time", today);
        long todayTimeout = mapper.selectCount(todayTimeoutWrapper);
        
        // 统计今日手动取消订单数
        QueryWrapper<Order> todayManualWrapper = new QueryWrapper<>();
        todayManualWrapper.eq("status", "3");
        todayManualWrapper.likeRight("cancel_time", today);
        long todayManual = mapper.selectCount(todayManualWrapper);
        
        // 计算异常订单占比
        long totalOrders = mapper.selectCount(null);
        String abnormalRate = "0%";
        if (totalOrders > 0) {
            double rate = (double) totalAbnormal / totalOrders * 100;
            abnormalRate = String.format("%.1f%%", rate);
        }
        
        result.put("totalAbnormal", totalAbnormal);
        result.put("manualCancel", manualCancel);
        result.put("timeoutCancel", timeoutCancel);
        result.put("todayAbnormal", todayAbnormal);
        result.put("todayTimeout", todayTimeout);
        result.put("todayManual", todayManual);
        result.put("abnormalRate", abnormalRate);
        
        return result;
    }
    
    /**
     * 根据订单类型查询订单列表
     */
    @Override
    @Transactional
    public List<Order> getOrderListByType(String keyword, String status, String orderType, String startTime, String endTime) {
        // 使用自定义SQL查询，包含关联查询
        List<Order> orders = mapper.getListByType(keyword, status, orderType, startTime, endTime);
        
        // 计算剩余时间（仅对待支付订单）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        String nowStr = sdf.format(now);
        
        for (Order order : orders) {
            if ("1".equals(order.getStatus()) && order.getExpireTime() != null) {
                try {
                    Date expireTime = sdf.parse(order.getExpireTime());
                    long remaining = expireTime.getTime() - now.getTime();
                    
                    if (remaining <= 0) {
                        // 订单已超时，自动更新状态为超时取消
                        order.setStatus("4");
                        order.setCancelTime(nowStr);
                        order.setCancelType("timeout");
                        order.setCancelReason("订单超时未支付，系统自动取消");
                        
                        // 更新数据库
                        mapper.updateById(order);
                        
                        // 记录超时日志
                        OrderTimeoutLog log = new OrderTimeoutLog();
                        log.setOrderId(order.getId());
                        log.setOrderNumber(order.getOrderNumber());
                        log.setUserId(order.getUserId());
                        log.setThingId(order.getThingId());
                        log.setCreateTime(order.getCreateTime());
                        log.setExpireTime(order.getExpireTime());
                        log.setCancelTime(nowStr);
                        
                        // 计算超时分钟数
                        long timeoutMillis = now.getTime() - expireTime.getTime();
                        int timeoutMinutes = (int) (timeoutMillis / 1000 / 60);
                        log.setTimeoutMinutes(timeoutMinutes);
                        log.setRemark("查询时自动取消超时订单");
                        
                        timeoutLogMapper.insert(log);
                        
                        logger.info("查询时发现超时订单并自动取消 - 订单ID: {}, 订单号: {}, 超时{}分钟", 
                            order.getId(), order.getOrderNumber(), timeoutMinutes);
                        
                        order.setRemainingTime(0L);
                        order.setIsTimeout(true);
                    } else {
                        order.setRemainingTime(remaining);
                        order.setIsTimeout(false);
                    }
                } catch (ParseException e) {
                    logger.error("解析过期时间失败: {}", e.getMessage());
                    order.setRemainingTime(0L);
                    order.setIsTimeout(true);
                }
            }
        }
        
        return orders;
    }
    
    /**
     * 获取订单详情（包含超时信息）
     */
    @Override
    @Transactional
    public Order getOrderDetail(Long id) {
        Order order = mapper.selectById(id);
        if (order == null) {
            return null;
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        String nowStr = sdf.format(now);
        
        // 如果是待支付订单，检查是否超时并自动更新状态
        if ("1".equals(order.getStatus()) && order.getExpireTime() != null) {
            try {
                Date expireTime = sdf.parse(order.getExpireTime());
                long remaining = expireTime.getTime() - now.getTime();
                
                if (remaining <= 0) {
                    // 订单已超时，自动更新状态为超时取消
                    order.setStatus("4");
                    order.setCancelTime(nowStr);
                    order.setCancelType("timeout");
                    order.setCancelReason("订单超时未支付，系统自动取消");
                    
                    // 更新数据库
                    mapper.updateById(order);
                    
                    // 记录超时日志
                    OrderTimeoutLog log = new OrderTimeoutLog();
                    log.setOrderId(order.getId());
                    log.setOrderNumber(order.getOrderNumber());
                    log.setUserId(order.getUserId());
                    log.setThingId(order.getThingId());
                    log.setCreateTime(order.getCreateTime());
                    log.setExpireTime(order.getExpireTime());
                    log.setCancelTime(nowStr);
                    
                    // 计算超时分钟数
                    long timeoutMillis = now.getTime() - expireTime.getTime();
                    int timeoutMinutes = (int) (timeoutMillis / 1000 / 60);
                    log.setTimeoutMinutes(timeoutMinutes);
                    log.setRemark("查询订单详情时自动取消超时订单");
                    
                    timeoutLogMapper.insert(log);
                    
                    logger.info("查询订单详情时发现超时订单并自动取消 - 订单ID: {}, 订单号: {}, 超时{}分钟", 
                        order.getId(), order.getOrderNumber(), timeoutMinutes);
                    
                    order.setRemainingTime(0L);
                    order.setIsTimeout(true);
                } else {
                    order.setRemainingTime(remaining);
                    order.setIsTimeout(false);
                }
            } catch (ParseException e) {
                logger.error("解析过期时间失败: {}", e.getMessage());
                order.setRemainingTime(0L);
                order.setIsTimeout(true);
            }
        }
        
        // 如果是超时取消的订单，计算超时分钟数
        if ("4".equals(order.getStatus()) && order.getExpireTime() != null && order.getCancelTime() != null) {
            try {
                Date expireTime = sdf.parse(order.getExpireTime());
                Date cancelTime = sdf.parse(order.getCancelTime());
                long timeoutMillis = cancelTime.getTime() - expireTime.getTime();
                int timeoutMinutes = (int) (timeoutMillis / 1000 / 60);
                // 可以将超时分钟数存储在remark字段中返回
                order.setRemark("超时" + timeoutMinutes + "分钟后被系统自动取消");
            } catch (ParseException e) {
                logger.error("解析时间失败: {}", e.getMessage());
            }
        }
        
        return order;
    }
    
    /**
     * 确认订单完成
     */
    @Override
    @Transactional
    public void confirmOrderComplete(Long orderId, Long userId, Long thingId, Integer rating, String comment) {
        // 1. 验证订单是否存在
        Order order = mapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 2. 验证订单是否属于该用户
        if (!order.getUserId().equals(String.valueOf(userId))) {
            throw new RuntimeException("无权操作此订单");
        }
        
        // 3. 验证订单状态是否为已支付（status='2'）
        if (!"2".equals(order.getStatus())) {
            throw new RuntimeException("只有已支付的订单才能确认完成");
        }
        
        // 4. 更新家政服务状态为空闲（service_status='0'）
        Thing thing = thingMapper.selectById(thingId);
        if (thing == null) {
            throw new RuntimeException("家政服务不存在");
        }
        
        thing.setServiceStatus("0");
        thingMapper.updateById(thing);
        
        // 5. 更新订单完成时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String completeTime = sdf.format(new Date());
        order.setCompleteTime(completeTime);
        order.setStatus("5"); // 更新订单状态为已完成
        mapper.updateById(order);
        
        // 6. 可选：记录用户评价信息（如果提供了评分或评论）
        if (rating != null || (comment != null && !comment.trim().isEmpty())) {
            // 记录评价信息到日志，实际项目中可以保存到评论表
            logger.info("订单完成，用户评价 - 订单ID: {}, 评分: {}, 评论: {}", orderId, rating, comment);
        }
        
        logger.info("订单确认完成 - 订单ID: {}, 用户ID: {}, 家政服务ID: {}, 完成时间: {}", 
            orderId, userId, thingId, completeTime);
    }
}
