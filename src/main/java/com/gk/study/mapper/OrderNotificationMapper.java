package com.gk.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gk.study.entity.OrderNotification;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 订单通知Mapper接口
 */
@Mapper
public interface OrderNotificationMapper extends BaseMapper<OrderNotification> {

    /**
     * 插入订单通知
     */
    @Insert("INSERT INTO b_order_notification(order_id, service_user_id, customer_user_id, " +
            "thing_id, thing_title, notification_type, status, content, create_time, " +
            "order_time, customer_name, customer_mobile, customer_address, appointment_time, remark) " +
            "VALUES(#{orderId}, #{serviceUserId}, #{customerUserId}, #{thingId}, #{thingTitle}, " +
            "#{notificationType}, #{status}, #{content}, #{createTime}, #{orderTime}, " +
            "#{customerName}, #{customerMobile}, #{customerAddress}, #{appointmentTime}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderNotification notification);

    /**
     * 根据服务人员ID查询通知列表
     */
    @Select("SELECT * FROM b_order_notification WHERE service_user_id = #{serviceUserId} " +
            "ORDER BY create_time DESC")
    List<OrderNotification> selectByServiceUserId(Long serviceUserId);

    /**
     * 根据服务人员ID查询未读通知
     */
    @Select("SELECT * FROM b_order_notification WHERE service_user_id = #{serviceUserId} " +
            "AND status = '未读' ORDER BY create_time DESC")
    List<OrderNotification> selectUnreadByServiceUserId(Long serviceUserId);

    /**
     * 统计未读通知数量
     */
    @Select("SELECT COUNT(*) FROM b_order_notification WHERE service_user_id = #{serviceUserId} " +
            "AND status = '未读'")
    int countUnreadByServiceUserId(Long serviceUserId);

    /**
     * 标记为已读
     */
    @Update("UPDATE b_order_notification SET status = '已读', read_time = #{readTime} " +
            "WHERE id = #{id}")
    int markAsRead(@Param("id") Long id, @Param("readTime") String readTime);

    /**
     * 全部标记为已读
     */
    @Update("UPDATE b_order_notification SET status = '已读', read_time = #{readTime} " +
            "WHERE service_user_id = #{serviceUserId} AND status = '未读'")
    int markAllAsRead(@Param("serviceUserId") Long serviceUserId, @Param("readTime") String readTime);

    /**
     * 批量删除通知
     */
    @Delete("DELETE FROM b_order_notification WHERE id IN (${ids})")
    int deleteByIds(@Param("ids") String ids);
}
