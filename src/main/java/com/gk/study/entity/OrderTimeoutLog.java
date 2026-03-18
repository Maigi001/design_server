package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单超时取消日志实体类
 */
@Data
@TableName("b_order_timeout_log")
public class OrderTimeoutLog implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField
    private Long orderId; // 订单ID
    
    @TableField
    private String orderNumber; // 订单编号
    
    @TableField
    private String userId; // 用户ID
    
    @TableField
    private String thingId; // 服务ID
    
    @TableField
    private String createTime; // 订单创建时间
    
    @TableField
    private String expireTime; // 订单过期时间
    
    @TableField
    private String cancelTime; // 实际取消时间
    
    @TableField
    private Integer timeoutMinutes; // 超时分钟数
    
    @TableField
    private String remark; // 备注
}
