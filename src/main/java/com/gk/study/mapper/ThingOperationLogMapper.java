package com.gk.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gk.study.entity.ThingOperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 家政服务操作日志Mapper
 */
@Mapper
public interface ThingOperationLogMapper extends BaseMapper<ThingOperationLog> {
    
    /**
     * 查询日志列表(支持筛选)
     */
    @Select("<script>" +
            "SELECT * FROM b_thing_operation_log " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND thing_title LIKE CONCAT('%', #{keyword}, '%') " +
            "</if>" +
            "<if test='operationType != null and operationType != \"\"'>" +
            "AND operation_type = #{operationType} " +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND operate_time &gt;= #{startDate} " +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND operate_time &lt;= #{endDate} " +
            "</if>" +
            "ORDER BY operate_time DESC " +
            "<if test='pageSize != null'>" +
            "LIMIT #{offset}, #{pageSize} " +
            "</if>" +
            "</script>")
    List<ThingOperationLog> selectLogList(@Param("keyword") String keyword,
                                          @Param("operationType") String operationType,
                                          @Param("startDate") String startDate,
                                          @Param("endDate") String endDate,
                                          @Param("offset") Integer offset,
                                          @Param("pageSize") Integer pageSize);
    
    /**
     * 统计日志总数
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM b_thing_operation_log " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND thing_title LIKE CONCAT('%', #{keyword}, '%') " +
            "</if>" +
            "<if test='operationType != null and operationType != \"\"'>" +
            "AND operation_type = #{operationType} " +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND operate_time &gt;= #{startDate} " +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND operate_time &lt;= #{endDate} " +
            "</if>" +
            "</script>")
    Long countLogList(@Param("keyword") String keyword,
                      @Param("operationType") String operationType,
                      @Param("startDate") String startDate,
                      @Param("endDate") String endDate);
}