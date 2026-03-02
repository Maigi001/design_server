package com.gk.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gk.study.entity.ServiceRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 服务记录Mapper接口
 */
@Mapper
public interface ServiceRecordMapper extends BaseMapper<ServiceRecord> {

    /**
     * 插入服务记录
     */
    @Insert("INSERT INTO b_service_record(service_user_id, order_id, thing_id, " +
            "customer_user_id, service_time, status, create_time) " +
            "VALUES(#{serviceUserId}, #{orderId}, #{thingId}, #{customerUserId}, " +
            "#{serviceTime}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ServiceRecord record);

    /**
     * 根据服务人员ID查询服务记录
     */
    @Select("SELECT * FROM b_service_record WHERE service_user_id = #{serviceUserId} " +
            "ORDER BY create_time DESC")
    List<ServiceRecord> selectByServiceUserId(Long serviceUserId);

    /**
     * 根据服务人员ID和状态查询服务记录
     */
    @Select("SELECT * FROM b_service_record WHERE service_user_id = #{serviceUserId} " +
            "AND status = #{status} ORDER BY create_time DESC")
    List<ServiceRecord> selectByServiceUserIdAndStatus(@Param("serviceUserId") Long serviceUserId,
                                                        @Param("status") String status);

    /**
     * 更新服务记录状态
     */
    @Update("UPDATE b_service_record SET status = #{status}, complete_time = #{completeTime}, " +
            "remark = #{remark} WHERE id = #{id}")
    int updateStatus(ServiceRecord record);

    /**
     * 统计已完成服务数量
     */
    @Select("SELECT COUNT(*) FROM b_service_record WHERE service_user_id = #{serviceUserId} " +
            "AND status = '已完成'")
    int countCompletedByServiceUserId(Long serviceUserId);
}
