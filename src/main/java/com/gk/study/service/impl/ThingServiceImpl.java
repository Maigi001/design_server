package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.study.entity.Thing;
import com.gk.study.entity.ThingTag;
import com.gk.study.mapper.CommentMapper;
import com.gk.study.mapper.ThingMapper;
import com.gk.study.mapper.ThingTagMapper;
import com.gk.study.service.ThingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ThingServiceImpl extends ServiceImpl<ThingMapper, Thing> implements ThingService {
    @Autowired
    ThingMapper mapper;

    @Autowired
    ThingTagMapper thingTagMapper;

    @Autowired
    CommentMapper commentMapper;

    @Override
    public List<Thing> getThingList(String keyword, String sort, String c, String tag) {
        QueryWrapper<Thing> queryWrapper = new QueryWrapper<>();

        // 搜索
        queryWrapper.like(StringUtils.isNotBlank(keyword), "title", keyword);

        // 根据分类筛选
        if (StringUtils.isNotBlank(c) && !c.equals("-1")) {
            queryWrapper.eq(true, "classification_id", c);
        }
        
        // 排序 - 等级优先,然后按其他条件排序
        String orderSql = "CASE WHEN level = '金牌' THEN 1 WHEN level = '高级' THEN 2 WHEN level = '中级' THEN 3 WHEN level = '初级' THEN 4 ELSE 5 END";
        
        if (StringUtils.isNotBlank(sort)) {
            if (sort.equals("recent")) {
                queryWrapper.last("ORDER BY " + orderSql + ", create_time DESC");
            } else if (sort.equals("hot") || sort.equals("recommend")) {
                queryWrapper.last("ORDER BY " + orderSql + ", pv DESC");
            } else {
                queryWrapper.last("ORDER BY " + orderSql + ", create_time DESC");
            }
        } else {
            queryWrapper.last("ORDER BY " + orderSql + ", create_time DESC");
        }

        List<Thing> things = mapper.selectList(queryWrapper);

        // tag筛选
        if (StringUtils.isNotBlank(tag)) {
            List<Thing> tThings = new ArrayList<>();
            QueryWrapper<ThingTag> thingTagQueryWrapper = new QueryWrapper<>();
            thingTagQueryWrapper.eq("tag_id", tag);
            List<ThingTag> thingTagList = thingTagMapper.selectList(thingTagQueryWrapper);
            for (Thing thing : things) {
                for (ThingTag thingTag : thingTagList) {
                    if (thing.getId().equals(thingTag.getThingId())) {
                        tThings.add(thing);
                    }
                }
            }
            things.clear();
            things.addAll(tThings);
        }

        // 附加tag
        for (Thing thing : things) {
            QueryWrapper<ThingTag> thingTagQueryWrapper = new QueryWrapper<>();
            thingTagQueryWrapper.lambda().eq(ThingTag::getThingId, thing.getId());
            List<ThingTag> thingTags = thingTagMapper.selectList(thingTagQueryWrapper);
            List<Long> tags = thingTags.stream().map(ThingTag::getTagId).collect(Collectors.toList());
            thing.setTags(tags);
        }
        return things;
    }

    @Override
    public void createThing(Thing thing) {
        System.out.println(thing);
        thing.setCreateTime(String.valueOf(System.currentTimeMillis()));

        if (thing.getPv() == null) {
            thing.setPv("0");
        }
        if (thing.getScore() == null) {
            thing.setScore("0");
        }
        if (thing.getWishCount() == null) {
            thing.setWishCount("0");
        }
        // 设置默认等级为初级
        if (thing.getLevel() == null || thing.getLevel().isEmpty()) {
            thing.setLevel("初级");
        }
        // 设置默认好评率为0
        if (thing.getGoodRating() == null || thing.getGoodRating().isEmpty()) {
            thing.setGoodRating("0%");
        }
        // 设置默认服务状态为空闲
        if (thing.getServiceStatus() == null || thing.getServiceStatus().isEmpty()) {
            thing.setServiceStatus("0");
        }
        mapper.insert(thing);
        // 更新tag
        setThingTags(thing);
    }

    @Override
    public void deleteThing(String id) {
        mapper.deleteById(id);
    }

    @Override
    public void updateThing(Thing thing) {

        // 更新tag
        setThingTags(thing);

        mapper.updateById(thing);
    }

    @Override
    public Thing getThingById(String id) {
        Thing thing = mapper.selectById(id);
        if (thing != null) {
            thing.setPv(String.valueOf(Integer.parseInt(thing.getPv()) + 1));
            mapper.updateById(thing);
        }
        return thing;
    }
    
    @Override
    public Thing getThingByIdWithoutPv(String id) {
        return mapper.selectById(id);
    }

    // 心愿数加1
    @Override
    public void addWishCount(String thingId) {
        Thing thing = mapper.selectById(thingId);
        thing.setWishCount(String.valueOf(Integer.parseInt(thing.getWishCount()) + 1));
        mapper.updateById(thing);
    }

    // 收藏数加1
    @Override
    public void addCollectCount(String thingId) {
        Thing thing = mapper.selectById(thingId);
        thing.setCollectCount(String.valueOf(Integer.parseInt(thing.getCollectCount()) + 1));
        mapper.updateById(thing);
    }

    @Override
    public List<Thing> getUserThing(String userId) {
        QueryWrapper<Thing> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return mapper.selectList(queryWrapper);
    }

    @Override
    public List<Thing> getThingListWithStats() {
        // 获取所有家政服务
        QueryWrapper<Thing> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        List<Thing> things = mapper.selectList(queryWrapper);

        // 为每个家政服务计算统计数据
        DecimalFormat df = new DecimalFormat("#.##");
        for (Thing thing : things) {
            Long thingId = thing.getId();
            
            // 获取评论总数
            Long commentCount = commentMapper.getCommentCount(thingId);
            
            // 获取平均评分并更新到score字段
            Double avgRating = commentMapper.getAvgRating(thingId);
            if (avgRating != null) {
                thing.setScore(df.format(avgRating));
            } else {
                thing.setScore("0");
            }
            
            // 计算好评率(4星及以上为好评)
            if (commentCount > 0) {
                Long goodCommentCount = commentMapper.getGoodCommentCount(thingId, 4);
                double goodRating = (goodCommentCount * 100.0) / commentCount;
                thing.setGoodRating(df.format(goodRating) + "%");
            } else {
                thing.setGoodRating("0%");
            }
            
            // 确保等级字段有值
            if (thing.getLevel() == null || thing.getLevel().isEmpty()) {
                thing.setLevel("初级");
            }
        }
        
        return things;
    }

    public void setThingTags(Thing thing) {
        // 删除tag
        Map<String, Object> map = new HashMap<>();
        map.put("thing_id", thing.getId());
        thingTagMapper.deleteByMap(map);
        // 新增tag
        if (thing.getTags() != null) {
            for (Long tag : thing.getTags()) {
                ThingTag thingTag = new ThingTag();
                thingTag.setThingId(thing.getId());
                thingTag.setTagId(tag);
                thingTagMapper.insert(thingTag);
            }
        }
    }

}
