package com.gk.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gk.study.entity.Order;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    List<Order> getList();

    List<Order> getUserOrderList(String userId, String status);
    
    List<Order> getListByType(String keyword, String status, String orderType, String startTime, String endTime);
    
    /**
     * 家政服务人员根据状态查询订单列表
     * @param status 订单状态：1-待服务，3-已完成
     * @return 订单列表
     */
    List<Order> getServiceUserOrderList(String status);
}
