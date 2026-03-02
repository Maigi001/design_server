package com.gk.study.controller;

import com.gk.study.common.APIResponse;
import com.gk.study.common.ResponeCode;
import com.gk.study.entity.OpLog;
import com.gk.study.entity.ThingOperationLog;
import com.gk.study.service.OpLogService;
import com.gk.study.service.ThingOperationLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

// 负责操作日志和登录日志
@RestController
@RequestMapping("/opLog")
public class OpLogController {

    private final static Logger logger = LoggerFactory.getLogger(OpLogController.class);

    @Autowired
    OpLogService service;
    
    @Autowired
    ThingOperationLogService thingOperationLogService;

    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public APIResponse list(){
        List<OpLog> list =  service.getOpLogList();
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }

    @RequestMapping(value = "/loginLogList", method = RequestMethod.GET)
    public APIResponse loginLogList(){
        List<OpLog> list =  service.getLoginLogList();
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    @Transactional
    public APIResponse create(OpLog opLog) throws IOException {
        service.createOpLog(opLog);
        return new APIResponse(ResponeCode.SUCCESS, "创建成功");
    }

    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public APIResponse delete(String ids){
        System.out.println("ids===" + ids);
        // 批量删除
        String[] arr = ids.split(",");
        for (String id : arr) {
            service.deleteOpLog(id);
        }
        return new APIResponse(ResponeCode.SUCCESS, "删除成功");
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @Transactional
    public APIResponse update(OpLog opLog) throws IOException {
        service.updateOpLog(opLog);
        return new APIResponse(ResponeCode.SUCCESS, "更新成功");
    }
    
    // ==================== 家政操作日志相关接口 ====================
    
    /**
     * 查询家政操作日志列表
     * 功能说明: 查询所有家政操作日志,按操作时间倒序排列
     * 接口地址: GET /api/opLog/thingLogList
     */
    @RequestMapping(value = "/thingLogList", method = RequestMethod.GET)
    public APIResponse thingLogList() {
        List<ThingOperationLog> list = thingOperationLogService.getThingLogList();
        return new APIResponse(ResponeCode.SUCCESS, "查询成功", list);
    }

    /**
     * 创建家政操作日志
     * 功能说明: 手动创建一条操作日志(主要用于测试或补录)
     * 接口地址: POST /api/opLog/createThingLog
     * 
     * 请求参数(Form Data):
     * - thingId: 家政服务ID(必填)
     * - thingTitle: 家政服务名称(必填)
     * - operationType: 操作类型(必填) - create/update/delete/online/offline/price_change
     * - operationDesc: 操作描述(选填)
     * - operatorId: 操作人ID(选填)
     * - operatorName: 操作人名称(选填)
     * - operateIp: 操作IP(选填)
     * - operateLocation: 操作地点(选填)
     * - beforeData: 变更前数据JSON字符串(选填)
     * - afterData: 变更后数据JSON字符串(选填)
     * - remark: 备注(选填)
     */
    @RequestMapping(value = "/createThingLog", method = RequestMethod.POST)
    @Transactional
    public APIResponse createThingLog(ThingOperationLog log) {
        thingOperationLogService.createThingLog(log);
        return new APIResponse(ResponeCode.SUCCESS, "创建成功");
    }

    /**
     * 删除家政操作日志
     * 功能说明: 批量删除操作日志
     * 接口地址: POST /api/opLog/deleteThingLog
     * 
     * 请求参数(支持多种格式):
     * 1. Query参数: ?ids=1,2,3
     * 2. Form Data: ids=1,2,3
     * 3. JSON Body: {"ids": "1,2,3"}
     * 
     * 参数说明:
     * - ids: 日志ID,多个用逗号分隔(必填)
     */
    @RequestMapping(value = "/deleteThingLog", method = RequestMethod.POST)
    public APIResponse deleteThingLog(@RequestParam(required = false) String ids, 
                                     @org.springframework.web.bind.annotation.RequestBody(required = false) Map<String, Object> body) {
        // 优先从RequestParam获取,如果为空则从RequestBody获取
        String idsParam = ids;
        
        if ((idsParam == null || idsParam.trim().isEmpty()) && body != null && body.containsKey("ids")) {
            idsParam = String.valueOf(body.get("ids"));
            logger.info("从RequestBody中获取ids参数={}", idsParam);
        } else {
            logger.info("从RequestParam中获取ids参数={}", idsParam);
        }
        
        // 参数验证
        if (idsParam == null || idsParam.trim().isEmpty() || "null".equals(idsParam)) {
            logger.error("删除失败: ids参数为空");
            return new APIResponse(ResponeCode.FAIL, "ids参数不能为空");
        }
        
        try {
            // 批量删除
            String[] arr = idsParam.split(",");
            logger.info("准备删除{}条日志", arr.length);
            
            for (String id : arr) {
                if (id != null && !id.trim().isEmpty()) {
                    thingOperationLogService.deleteThingLog(id.trim());
                    logger.info("成功删除日志ID: {}", id.trim());
                }
            }
            return new APIResponse(ResponeCode.SUCCESS, "删除成功");
        } catch (Exception e) {
            logger.error("删除日志失败", e);
            return new APIResponse(ResponeCode.FAIL, "删除失败: " + e.getMessage());
        }
    }

}
