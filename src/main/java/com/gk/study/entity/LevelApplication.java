package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("b_level_application")
public class LevelApplication implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    public Long id;
    
    @TableField
    public Long thingId; // 家政服务ID
    
    @TableField(exist = false)
    public String thingTitle; // 家政服务标题
    
    @TableField
    public String currentLevel; // 当前等级
    
    @TableField
    public String applyLevel; // 申请等级
    
    @TableField
    public String applyReason; // 申请理由
    
    @TableField
    public String status; // 状态:待审核、已通过、已拒绝
    
    @TableField
    public String applyTime; // 申请时间
    
    @TableField
    public String reviewTime; // 审核时间
    
    @TableField
    public String reviewRemark; // 审核备注
    
    @TableField
    public String reviewerId; // 审核人ID
    
    @TableField(exist = false)
    public String reviewerName; // 审核人姓名
    
    @TableField
    public String userId; // 申请人ID
    
    @TableField(exist = false)
    public String username; // 申请人姓名
    
    @TableField(exist = false)
    public String mobile; // 联系电话
    
    @TableField(exist = false)
    public String classificationTitle; // 分类标题
    
    @TableField(exist = false)
    public String avgRating; // 平均评分
    
    @TableField(exist = false)
    public String goodRating; // 好评率
    
    @TableField(exist = false)
    public String commentCount; // 评价数量
}
