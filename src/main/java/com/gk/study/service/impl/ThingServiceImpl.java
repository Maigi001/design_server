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
import com.gk.study.service.ThingOperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ThingServiceImpl extends ServiceImpl<ThingMapper, Thing> implements ThingService {
    @Autowired
    ThingMapper mapper;

    @Autowired
    ThingTagMapper thingTagMapper;

    @Autowired
    CommentMapper commentMapper;
    
    @Autowired
    ThingOperationLogService operationLogService;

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
    @Transactional(rollbackFor = Exception.class)
    public void createThing(Thing thing) {
        System.out.println(thing);
        
        // 1. 验证价格
        validatePrice(thing.getPrice(), "平日价格");
        validatePrice(thing.getWeekendPrice(), "周末价格");
        validatePrice(thing.getHolidayPrice(), "节假日价格");
        
        // 2. 设置默认价格
        setDefaultPrices(thing);
        
        // 3. 设置创建时间和默认值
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
        
        // 4. 插入数据
        mapper.insert(thing);
        
        // 5. 更新tag
        setThingTags(thing);
        
        // 6. 记录创建日志
        operationLogService.logAsync(thing.getId(), thing.getTitle(), "create",
            "新增家政服务", null, thing, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteThing(String id) {
        // 1. 查询要删除的记录
        Thing thing = mapper.selectById(id);
        
        if (thing != null) {
            // 2. 记录删除日志
            operationLogService.logAsync(thing.getId(), thing.getTitle(), "delete",
                "删除家政服务", thing, null, null);
        }
        
        // 3. 删除记录
        mapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateThing(Thing thing) {
        // 1. 查询原有数据
        Thing oldThing = mapper.selectById(thing.getId());
        if (oldThing == null) {
            throw new RuntimeException("家政服务不存在");
        }
        
        // 2. 验证价格
        validatePrice(thing.getPrice(), "平日价格");
        validatePrice(thing.getWeekendPrice(), "周末价格");
        validatePrice(thing.getHolidayPrice(), "节假日价格");
        
        // 3. 处理状态变更(上架/下架)
        if (!Objects.equals(oldThing.getStatus(), thing.getStatus())) {
            handleThingOffline(thing, oldThing);
        }
        
        // 4. 检测价格变更
        boolean priceChanged = isPriceChanged(oldThing, thing);
        
        // 5. 更新tag
        setThingTags(thing);
        
        // 6. 更新数据
        mapper.updateById(thing);
        
        // 7. 记录操作日志
        operationLogService.logAsync(thing.getId(), thing.getTitle(), "update",
            "修改家政信息", oldThing, thing, null);
        
        // 8. 如果价格变更,额外记录价格变更日志
        if (priceChanged) {
            String changeDesc = generatePriceChangeDesc(oldThing, thing);
            operationLogService.logAsync(thing.getId(), thing.getTitle(), "price_change",
                changeDesc, oldThing, thing, null);
        }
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
    public List<Thing> getUserThing(String serviceUserId) {
        QueryWrapper<Thing> queryWrapper = new QueryWrapper<>();
        // 如果serviceUserId为空或空字符串,返回空列表
        if (serviceUserId == null || serviceUserId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        // 将String类型的serviceUserId转换为Long类型进行查询
        try {
            Long userIdLong = Long.parseLong(serviceUserId);
            queryWrapper.eq("service_user_id", userIdLong);
        } catch (NumberFormatException e) {
            // 如果转换失败,返回空列表
            return new ArrayList<>();
        }
        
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
    
    /**
     * 验证价格格式
     */
    private void validatePrice(String price, String priceName) {
        if (price != null && !price.isEmpty()) {
            try {
                BigDecimal priceValue = new BigDecimal(price);
                if (priceValue.compareTo(BigDecimal.ZERO) < 0) {
                    throw new RuntimeException(priceName + "不能为负数");
                }
                // 限制小数位数为2位
                if (priceValue.scale() > 2) {
                    throw new RuntimeException(priceName + "最多保留两位小数");
                }
            } catch (NumberFormatException e) {
                throw new RuntimeException(priceName + "格式不正确");
            }
        }
    }
    
    /**
     * 设置默认价格(如果周末价格或节假日价格未设置,使用平日价格)
     */
    private void setDefaultPrices(Thing thing) {
        if (thing.getWeekendPrice() == null || thing.getWeekendPrice().isEmpty()) {
            thing.setWeekendPrice(thing.getPrice());
        }
        if (thing.getHolidayPrice() == null || thing.getHolidayPrice().isEmpty()) {
            thing.setHolidayPrice(thing.getPrice());
        }
    }
    
    /**
     * 检测价格是否发生变更
     */
    private boolean isPriceChanged(Thing oldThing, Thing newThing) {
        return !Objects.equals(oldThing.getPrice(), newThing.getPrice())
            || !Objects.equals(oldThing.getWeekendPrice(), newThing.getWeekendPrice())
            || !Objects.equals(oldThing.getHolidayPrice(), newThing.getHolidayPrice());
    }
    
    /**
     * 生成价格变更描述
     */
    private String generatePriceChangeDesc(Thing oldThing, Thing newThing) {
        StringBuilder desc = new StringBuilder("价格变更:");
        
        if (!Objects.equals(oldThing.getPrice(), newThing.getPrice())) {
            desc.append(String.format("平日价格从%s元调整为%s元;", 
                oldThing.getPrice(), newThing.getPrice()));
        }
        if (!Objects.equals(oldThing.getWeekendPrice(), newThing.getWeekendPrice())) {
            desc.append(String.format("周末价格从%s元调整为%s元;", 
                oldThing.getWeekendPrice(), newThing.getWeekendPrice()));
        }
        if (!Objects.equals(oldThing.getHolidayPrice(), newThing.getHolidayPrice())) {
            desc.append(String.format("节假日价格从%s元调整为%s元;", 
                oldThing.getHolidayPrice(), newThing.getHolidayPrice()));
        }
        
        return desc.toString();
    }
    
    /**
     * 验证下架参数
     */
    private void validateOffline(Thing thing) {
        if ("1".equals(thing.getStatus())) {
            // 必须提供下架类型
            if (thing.getOfflineType() == null || thing.getOfflineType().isEmpty()) {
                throw new RuntimeException("下架时必须选择下架方式");
            }
            
            // 手动停售必须提供原因
            if ("manual".equals(thing.getOfflineType())) {
                if (thing.getOfflineReason() == null || thing.getOfflineReason().isEmpty()) {
                    throw new RuntimeException("手动停售必须填写停售原因");
                }
                if (thing.getOfflineReason().trim().length() < 5) {
                    throw new RuntimeException("停售原因至少需要5个字符");
                }
            }
        }
    }
    
    /**
     * 处理家政服务下架
     */
    private void handleThingOffline(Thing thing, Thing oldThing) {
        String oldStatus = oldThing.getStatus();
        String newStatus = thing.getStatus();
        
        // 上架 -> 下架
        if ("0".equals(oldStatus) && "1".equals(newStatus)) {
            // 验证下架参数
            validateOffline(thing);
            
            // 设置下架时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            thing.setOfflineTime(sdf.format(new Date()));
            
            // 记录下架日志
            String offlineTypeDesc = "clear".equals(thing.getOfflineType()) ? "库存清零" : "手动停售";
            operationLogService.logAsync(thing.getId(), thing.getTitle(), "offline",
                "下架方式:" + offlineTypeDesc, oldThing, thing, thing.getOfflineReason());
        }
        // 下架 -> 上架
        else if ("1".equals(oldStatus) && "0".equals(newStatus)) {
            // 清空下架信息
            thing.setOfflineType(null);
            thing.setOfflineReason(null);
            thing.setOfflineTime(null);
            
            // 记录上架日志
            operationLogService.logAsync(thing.getId(), thing.getTitle(), "online",
                "家政服务重新上架", oldThing, thing, null);
        }
    }

}
