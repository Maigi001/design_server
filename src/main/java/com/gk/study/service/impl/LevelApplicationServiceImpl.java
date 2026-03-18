package com.gk.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gk.study.entity.Classification;
import com.gk.study.entity.LevelApplication;
import com.gk.study.entity.Thing;
import com.gk.study.mapper.ClassificationMapper;
import com.gk.study.mapper.CommentMapper;
import com.gk.study.mapper.LevelApplicationMapper;
import com.gk.study.mapper.ThingMapper;
import com.gk.study.service.LevelApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
public class LevelApplicationServiceImpl implements LevelApplicationService {

    @Autowired
    private LevelApplicationMapper levelApplicationMapper;

    @Autowired
    private ThingMapper thingMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ClassificationMapper classificationMapper;

    @Override
    public List<LevelApplication> getList() {
        return levelApplicationMapper.selectAllWithDetails();
    }

    @Override
    public List<LevelApplication> getListByStatus(String status) {
        return levelApplicationMapper.selectByStatus(status);
    }

    @Override
    public List<LevelApplication> getListByUserId(String userId) {
        return levelApplicationMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public void createApplication(LevelApplication application) {
        // 设置申请时间
        application.setApplyTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        // 设置状态为待审核
        application.setStatus("待审核");
        levelApplicationMapper.insert(application);
    }

    @Override
    @Transactional
    public void reviewApplication(Long id, String status, String reviewRemark, String reviewerId) {
        LevelApplication application = levelApplicationMapper.selectById(id);
        if (application == null) {
            throw new RuntimeException("申请记录不存在");
        }

        // 更新申请状态
        application.setStatus(status);
        application.setReviewRemark(reviewRemark);
        application.setReviewerId(reviewerId);
        application.setReviewTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        levelApplicationMapper.updateById(application);

        // 如果审核通过，更新家政服务的等级
        if ("已通过".equals(status)) {
            Thing thing = thingMapper.selectById(application.getThingId());
            if (thing != null) {
                thing.setLevel(application.getApplyLevel());
                thingMapper.updateById(thing);
            }
        }
    }

    @Override
    @Transactional
    public void deleteApplication(String ids) {
        String[] idsArr = ids.split(",");
        Arrays.stream(idsArr).forEach(id -> {
            levelApplicationMapper.deleteById(Long.parseLong(id));
        });
    }

    @Override
    public LevelApplication getThingStats(Long thingId) {
        LevelApplication stats = new LevelApplication();
        stats.setThingId(thingId);

        // 获取评论总数
        Long commentCount = commentMapper.getCommentCount(thingId);
        stats.setCommentCount(String.valueOf(commentCount));

        // 获取平均评分
        Double avgRating = commentMapper.getAvgRating(thingId);
        if (avgRating != null) {
            DecimalFormat df = new DecimalFormat("#.##");
            stats.setAvgRating(df.format(avgRating));
        } else {
            stats.setAvgRating("0");
        }

        // 获取好评率(4星及以上为好评)
        if (commentCount > 0) {
            Long goodCommentCount = commentMapper.getGoodCommentCount(thingId, 4);
            double goodRating = (goodCommentCount * 100.0) / commentCount;
            DecimalFormat df = new DecimalFormat("#.##");
            stats.setGoodRating(df.format(goodRating) + "%");
        } else {
            stats.setGoodRating("0%");
        }

        // 获取家政服务信息（包括当前等级、user_id、mobile、分类标题）
            Thing thing = thingMapper.selectById(thingId);
            if (thing != null) {
                stats.setCurrentLevel(thing.getLevel() != null ? thing.getLevel() : "初级");
                stats.setUserId(thing.getUserId());
                stats.setMobile(thing.getMobile());
                
                // 根据classificationId获取分类标题
                if (thing.getClassificationId() != null) {
                    Classification classification = classificationMapper.selectById(thing.getClassificationId());
                    if (classification != null) {
                        stats.setClassificationTitle(classification.getTitle());
                    }
                }
            }

        return stats;
    }
}
