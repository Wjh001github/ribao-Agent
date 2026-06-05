package com.bisp.cmcc.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.bisp.cmcc.service.IHzsSsoService;
import com.bisp.cmcc.service.IRemoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * @author zty
 * @create 2020-11-03 13:04
 */
@Service("hzsSsoService")
public class HzsSsoServiceImpl implements IHzsSsoService {

    @Autowired
    IRemoteService remoteService;

    @Override
    public JSONObject verifyToken(String token,String appId){
        Map operatorMap= remoteService.ssoCheck(token,appId);
        JSONObject jsonObject = new JSONObject(operatorMap);
       return jsonObject;
    }

}
