package com.gk.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;

@Data
@TableName("b_thing")
public class Thing implements Serializable {
    @TableId(value = "id",type = IdType.AUTO)
    public Long id;
    @TableField
    public String title;
    @TableField
    public String cover;
    @TableField
    public String description;
    @TableField
    public String price;
    @TableField
    public String status;
    @TableField
    public String createTime;
    @TableField
    public String score;
    @TableField
    public String mobile;
    @TableField
    public String age;
    @TableField
    public String sex;
    @TableField
    public String location;
    @TableField
    public String pv;
    @TableField
    public String recommendCount;
    @TableField
    public String wishCount;
    @TableField
    public String collectCount;
    @TableField
    public String level; // 等级:初级、中级、高级、金牌
    @TableField
    public String goodRating; // 好评率
    @TableField
    public String serviceStatus; // 服务状态:0-空闲,1-服务中
    
    // 价格档位相关字段
    @TableField
    public String weekendPrice; // 周末价格(元/小时)
    @TableField
    public String holidayPrice; // 节假日价格(元/小时)
    
    // 下架相关字段
    @TableField
    public String offlineType; // 下架类型:clear-库存清零,manual-手动停售
    @TableField
    public String offlineReason; // 下架原因(手动停售时必填)
    @TableField
    public String offlineTime; // 下架时间
    
    @TableField
    public Long classificationId;
    
    @TableField
    public Long serviceUserId; // 关联的家政服务人员ID
    @TableField
    public String serviceUsername; // 家政服务人员用户名

    @TableField(exist = false)
    public List<Long> tags; // 标签

    @TableField(exist = false)
    public MultipartFile imageFile;

    @TableField
    public String userId;
}
