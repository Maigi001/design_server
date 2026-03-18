package com.gk.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gk.study.entity.OrderTimeoutLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单超时日志Mapper
 */
@Mapper
public interface OrderTimeoutLogMapper extends BaseMapper<OrderTimeoutLog> {
}
