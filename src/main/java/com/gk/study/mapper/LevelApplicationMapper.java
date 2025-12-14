package com.gk.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gk.study.entity.LevelApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LevelApplicationMapper extends BaseMapper<LevelApplication> {
    
    @Select("SELECT la.*, t.title as thingTitle, u.username as username " +
            "FROM b_level_application la " +
            "LEFT JOIN b_thing t ON la.thing_id = t.id " +
            "LEFT JOIN b_user u ON la.user_id = u.id " +
            "ORDER BY la.apply_time DESC")
    List<LevelApplication> selectAllWithDetails();
    
    @Select("SELECT la.*, t.title as thingTitle, u.username as username " +
            "FROM b_level_application la " +
            "LEFT JOIN b_thing t ON la.thing_id = t.id " +
            "LEFT JOIN b_user u ON la.user_id = u.id " +
            "WHERE la.status = #{status} " +
            "ORDER BY la.apply_time DESC")
    List<LevelApplication> selectByStatus(String status);
    
    @Select("SELECT la.*, t.title as thingTitle, u.username as username " +
            "FROM b_level_application la " +
            "LEFT JOIN b_thing t ON la.thing_id = t.id " +
            "LEFT JOIN b_user u ON la.user_id = u.id " +
            "WHERE la.user_id = #{userId} " +
            "ORDER BY la.apply_time DESC")
    List<LevelApplication> selectByUserId(String userId);
}