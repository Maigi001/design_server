package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 服务记录实体类
 */
@Data
@TableName("b_service_record")
public class ServiceRecord implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField
    private Long serviceUserId; // 家政服务人员ID
    
    @TableField
    private Long orderId; // 订单ID
    
    @TableField
    private Long thingId; // 家政服务ID
    
    @TableField
    private Long customerUserId; // 客户ID
    
    @TableField
    private String serviceTime; // 服务时间
    
    @TableField
    private String completeTime; // 完成时间
    
    @TableField
    private String status; // 状态: 待服务、服务中、已完成、已取消
    
    @TableField
    private String remark; // 备注
    
    @TableField
    private String createTime; // 创建时间
}
