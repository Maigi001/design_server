package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 家政服务操作日志实体类
 */
@Data
@TableName("b_thing_operation_log")
public class ThingOperationLog implements Serializable {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField
    private Long thingId; // 家政服务ID
    
    @TableField
    private String thingTitle; // 家政服务名称(冗余字段)
    
    @TableField
    private String operationType; // 操作类型:create、update、delete、online、offline、price_change
    
    @TableField
    private String operationDesc; // 操作描述
    
    @TableField
    private Long operatorId; // 操作人ID
    
    @TableField
    private String operatorName; // 操作人名称
    
    @TableField
    private String operateTime; // 操作时间
    
    @TableField
    private String operateIp; // 操作IP地址
    
    @TableField
    private String operateLocation; // 操作地点(根据IP解析)
    
    @TableField
    private String beforeData; // 变更前的数据快照(JSON格式)
    
    @TableField
    private String afterData; // 变更后的数据快照(JSON格式)
    
    @TableField
    private String remark; // 备注信息
    
    @TableField
    private String createTime; // 记录创建时间
}