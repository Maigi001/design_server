package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.Order;
import com.gk.study.entity.Thing;
import com.gk.study.service.OrderService;
import com.gk.study.mapper.OrderMapper;
import com.gk.study.mapper.ThingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    @Autowired
    OrderMapper mapper;
    
    @Autowired
    ThingMapper thingMapper;

    @Override
    public List<Order> getOrderList() {
        return mapper.getList();
    }

    @Override
    public void createOrder(Order order) {
        long ct = System.currentTimeMillis();
        order.setOrderTime(String.valueOf(ct));
        order.setOrderNumber(String.valueOf(ct));
        order.setStatus("1");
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
    public List<Order> getUserOrderList(String userId, String status) {
        return mapper.getUserOrderList(userId, status);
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
}
