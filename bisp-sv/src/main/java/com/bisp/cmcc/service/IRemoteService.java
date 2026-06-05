package com.bisp.cmcc.service;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * @Author duanxp@asiainfo.com
 * @Description // 调用远程提供的各种服务
 * @Date 9:47 2021/10/8
 * @Param
 * @return
 **/
public interface IRemoteService {

    /**
     * @Author duanxp@asiainfo.com
     * @Description // 保存前端服务日志
     * @Date 10:22 2021/10/8
     * @Param [jsonParam]
     * @return void
     **/
    public void webIpuLogSave(JSONObject jsonParam);

    public Map ssoCheck(String appId, String token);
}
