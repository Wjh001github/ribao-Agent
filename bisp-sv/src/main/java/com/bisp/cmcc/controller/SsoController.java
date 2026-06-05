package com.bisp.cmcc.controller;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.bisp.base.utils.StringUtil;
import com.bisp.cmcc.contstant.SessionConstant;
import com.bisp.cmcc.service.IHzsSsoService;
import com.bisp.cmcc.service.IRouteService;
import com.bisp.cmcc.service.ITableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(value = "/hzsSso")
public class SsoController {

    @Autowired
    IHzsSsoService ihzsSsoService;
    @Autowired
    private IRouteService iRouteService;
    @Autowired
    private ITableService tableService;

    @RequestMapping(path = "/checkToken", method = RequestMethod.POST)
    @ResponseBody
    public JSONObject checkDemo(@RequestBody JSONObject param,HttpServletRequest request){
        String token = param.getString("token");
        String appId =param.getString("appId");
        JSONObject operatorMap =ihzsSsoService.verifyToken(token,appId);
        JSONObject jsonObject = new JSONObject();
        JSONObject jsonInfo = new JSONObject();
//        System.out.println(operatorMap);
        if(operatorMap!= null) {
            jsonObject.put("msg", "查询成功！");
            jsonObject.put("code", "0");
            jsonObject.put("data", operatorMap);
            // 判断成功写session
            HttpSession session = request.getSession();
            // 判断是否验证成功
            String returnCode = operatorMap.getString("returnCode");
            if ("0000".equals(returnCode)) {
                // 验证成功写入session
                session.setAttribute(SessionConstant.SESSION_USER_LOGIN_ACCOUNT_ATTRIBUTE, "123345566");
            }
            return jsonObject;
        }
        else {
            jsonInfo.put("mainAcct", 0);
            jsonInfo.put("mobile", 0);
            jsonInfo.put("orgId", 0);
            jsonInfo.put("orgName", 0);
            jsonInfo.put("operatorId", 0);
            jsonInfo.put("operatorName", 0);
            jsonInfo.put("regionId", 0);
            jsonInfo.put("imei", 0);
            jsonInfo.put("macAddress", 0);
            jsonInfo.put("ip", 0);
            jsonInfo.put("terminalType", 0);

            jsonObject.put("msg", "查询失败！");
            jsonObject.put("code", "1");
            jsonObject.put("data", jsonInfo);
            return jsonObject;
        }


    }

    @RequestMapping(path = "/index", method = {RequestMethod.GET,RequestMethod.POST})
    public String index() {
        return "Hello World!";
    }

    @RequestMapping(path = "/findRouteInfo", method = {RequestMethod.GET,RequestMethod.POST})
    public JSONObject findRouteInfo() {
        JSONObject jsonObject = new JSONObject();
        //判断路由的table_id是否存在于table配置表中，如果存在 ==》 加载路由 不存在==》 不加载
        List<JSONObject> routeList = iRouteService.findRouteInfo();
        List<JSONObject> routeListExits = new ArrayList<>();
        for (JSONObject route : routeList) {
            long tableId = Long.parseLong(route.getString("table_id"));
            JSONObject table = tableService.findTableExits(tableId);
            if(ObjectUtil.isNotEmpty(table)){
               route.put("tableName","默认菜单" + route.getString("name"));
                if(StringUtil.isNotEmpty(table.getString("table_comment"))){
                    route.put("tableName",table.getString("table_comment"));
                }
                routeListExits.add(route);
            }
        }
        jsonObject.put("routes" , routeListExits);
        return jsonObject;
    }

    @RequestMapping(path = "/findRouteInfoForCurrent", method = {RequestMethod.GET,RequestMethod.POST})
    public JSONObject findRouteInfoForCurrent(@RequestBody JSONObject param) {
        JSONObject result = new JSONObject();
        String name = param.getString("name");
       JSONObject route =  iRouteService.findRouteInfoForCurrent(name);
       result.put("route",route);
       return result;
    }
}
