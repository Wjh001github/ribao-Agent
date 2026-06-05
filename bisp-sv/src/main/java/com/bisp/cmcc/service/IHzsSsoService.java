package com.bisp.cmcc.service;

import com.alibaba.fastjson.JSONObject;

/**
 * @author zty
 * @create 2020-11-03 13:03
 */
public interface IHzsSsoService {
    public JSONObject verifyToken(String token, String appId);
}
