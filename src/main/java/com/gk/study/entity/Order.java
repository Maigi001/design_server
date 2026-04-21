package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("b_order")
public class Order implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    public Long id;
    @TableField
    public String status;
    @TableField
    public String orderTime;
    @TableField
    public String payTime;
    @TableField
    public String thingId;
    @TableField
    public String userId;
    @TableField
    public String count;
    @TableField
    public String orderNumber; // 订单编号
    @TableField
    public String receiverAddress;
    @TableField
    public String receiverName;
    @TableField
    public String receiverPhone;
    @TableField
    public String remark;
    @TableField
    public Long serviceUserId; // 家政服务人员ID
    @TableField
    public String serviceUsername; // 家政服务人员用户名
    @TableField
    public String createTime; // 订单创建时间
    @TableField
    public String cancelTime; // 取消时间
    @TableField
    public String cancelType; // 取消类型: manual-手动取消, timeout-超时取消, system-系统取消
    @TableField
    public String cancelReason; // 取消原因
    @TableField
    public String expireTime; // 过期时间(创建时间+30分钟)
    @TableField
    public String appointmentTime; // 上门时间
    @TableField
    public String amount; // 订单金额
    @TableField
    public String completeTime; // 订单完成时间

    @TableField(exist = false)
    public String username; // 用户名
    @TableField(exist = false)
    public String title; // 商品名称
    @TableField(exist = false)
    public String cover; // 商品封面
    @TableField(exist = false)
    public String price; // 商品价格
    @TableField(exist = false)
    public Long remainingTime; // 剩余时间(毫秒)，仅用于待支付订单
    @TableField(exist = false)
    public Boolean isTimeout; // 是否超时

}
