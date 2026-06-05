package com.bisp.cmcc.service.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bisp.cmcc.service.IRemoteService;
import com.bisp.common.util.ObjUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author duanxp@asiainfo.com
 * @Description // 调用 远端服务 的服务实现类
 * @Date 10:52 2021/10/8
 * @Param
 * @return
 **/
@Service
public class RemoteServiceImpl implements IRemoteService {
    private static transient Log log = LogFactory.getLog(RemoteServiceImpl.class);

    @Value("${ca.weblog.url}")
    private String weblogUrl;

    @Value("${ca.sso.url}")
    private String ssoUrl;

    @Override
    public void webIpuLogSave(JSONObject jsonParam) {
        HttpUtil.post(weblogUrl, jsonParam.toString(), 2000);
    }

    @Override
    public Map ssoCheck(String appId, String token) {
        Map map = new HashMap();
        try {
            if (ssoUrl.equals("")) {
                return map;
            }
            String strAppId = ObjUtil.getObjValue(appId);
            String strToken = ObjUtil.getObjValue(token);
            if (strAppId.equals("") || strToken.equals("")) {
                return map;
            }
            ssoUrl = ssoUrl + "checkToken";

            String strPostBody = "{\"appId\":\"" + strAppId + "\",\"token\":\"" + strToken + "\"}";

            //Document doc= Jsoup.connect(strUrl).postDataCharset("utf-8").requestBody(strPostBody).timeout(12000).ignoreContentType(true).post();
            String strResult = Jsoup.connect(ssoUrl).userAgent("Mozilla/5.0").timeout(10 * 1000).method(Connection.Method.POST).header("Content-Type", "application/json").header("kbn-name", "kibana").header("kbn-version", "5.6.3").data("a", "b").requestBody(strPostBody).followRedirects(true).ignoreContentType(true).execute().body();
            //String strResult=ObjUtil.getObjValue(doc.body().html());

            if (strResult.equals("")) {
                return map;
            }
            if (strResult != null && !strResult.equals("")) {
                Map<String, String> respStrMap = (Map<String, String>) JSON.parse(strResult);

                String strReturnCode = respStrMap.get("returnCode");

                if (strReturnCode != null && strReturnCode.equals("0000")) {
                    return respStrMap;
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return map;
    }
}
