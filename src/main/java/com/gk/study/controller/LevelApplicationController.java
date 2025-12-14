package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.LevelApplication;
import com.gk.study.permission.Access;
import com.gk.study.permission.AccessLevel;
import com.gk.study.service.LevelApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/levelApplication")
public class LevelApplicationController {

    private final static Logger logger = LoggerFactory.getLogger(LevelApplicationController.class);

    @Autowired
    private LevelApplicationService service;

    /**
     * 获取所有晋级申请列表(管理员)
     */
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(@RequestParam(required = false) String status) {
        List<LevelApplication> list;
        if (status != null && !status.isEmpty()) {
            list = service.getListByStatus(status);
        } else {
            list = service.getList();
        }
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }

    /**
     * 获取用户的晋级申请列表
     */
    @RequestMapping(value = "/userList", method = RequestMethod.GET)
    public APIResponse userList(@RequestParam String userId) {
        List<LevelApplication> list = service.getListByUserId(userId);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }

    /**
     * 获取家政服务的统计信息(用于晋级申请)
     */
    @RequestMapping(value = "/thingStats", method = RequestMethod.GET)
    public APIResponse thingStats(@RequestParam Long thingId) {
        LevelApplication stats = service.getThingStats(thingId);
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", stats);
    }

    /**
     * 创建晋级申请
     */
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @Transactional
    public APIResponse create(@RequestBody LevelApplication application) throws IOException {
        service.createApplication(application);
        return new APIResponse(ResponeCode.SUCCESS, "创建成功");
    }

    /**
     * 审核晋级申请(管理员)
     */
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/review", method = RequestMethod.POST)
    @Transactional
    public APIResponse review(@RequestParam Long id,
                               @RequestParam String status,
                               @RequestParam(required = false) String reviewRemark,
                               @RequestParam String reviewerId) throws IOException {
        service.reviewApplication(id, status, reviewRemark, reviewerId);
        return new APIResponse(ResponeCode.SUCCESS, "审核成功");
    }

    /**
     * 删除晋级申请(管理员)
     */
    @Access(level = AccessLevel.ADMIN)
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public APIResponse delete(@RequestParam String ids) {
        service.deleteApplication(ids);
        return new APIResponse(ResponeCode.SUCCESS, "删除成功");
    }
}