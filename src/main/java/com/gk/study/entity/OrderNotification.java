package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单通知实体类
 */
@Data
@TableName("b_order_notification")
public class OrderNotification implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField
    private Long orderId; // 订单ID
    
    @TableField
    private Long serviceUserId; // 家政服务人员ID
    
    @TableField
    private Long customerUserId; // 客户ID
    
    @TableField
    private Long thingId; // 家政服务ID
    
    @TableField
    private String thingTitle; // 家政服务标题
    
    @TableField
    private String notificationType; // 通知类型: 新订单、订单取消、订单完成
    
    @TableField
    private String status; // 状态: 未读、已读
    
    @TableField
    private String content; // 通知内容
    
    @TableField
    private String createTime; // 创建时间
    
    @TableField
    private String readTime; // 读取时间
    
    @TableField
    private String orderTime; // 预约时间
    
    @TableField
    private String customerName; // 客户姓名
    
    @TableField
    private String customerMobile; // 客户手机号
    
    @TableField
    private String customerAddress; // 服务地址
    
    @TableField
    private String appointmentTime; // 上门时间
    
    @TableField
    private String remark; // 订单备注
}
