package com.bisp.cmcc.controller;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.bisp.cmcc.service.IRemoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * @Author duanxp@asiainfo.com
 * @Description // 调用 远端服务 的服务
 * @Date 14:59 2021/11/30
 * @Param
 **/
@RestController
@RequestMapping(value = "/remote")
public class RemoteController {
    private final Logger log = LoggerFactory.getLogger(RemoteController.class);

    @Autowired
    IRemoteService remoteService;

    @PostMapping("/log")
    @ResponseBody
    public JSONObject webIpuLogSave(@RequestBody JSONObject jsonParam) {
        try {
            // 调用时间 进行 格式转换
            Long invokeTime = jsonParam.getLong("invokeTime");
            jsonParam.put("invokeTime", DateUtil.format(new Date(invokeTime), "yyyyMMddHHmmss"));

            remoteService.webIpuLogSave(jsonParam);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
//            e.printStackTrace();
        }
        // 记录日志，都返回成功
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msg", "成功");
        jsonObject.put("code", "0");
        jsonObject.put("data", "");
        return jsonObject;
    }

}
