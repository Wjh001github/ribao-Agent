package com.bisp.cmcc.interceptor;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bisp.cmcc.contstant.SessionConstant;
import org.mybatis.logging.Logger;
import org.mybatis.logging.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 实现指定接口目录拦截
 *
 * @author zty
 */
@Service
public class UserSsoInterceptor implements HandlerInterceptor {

    protected Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 声明返回结果
        JSONObject jsonObject = new JSONObject();
        HttpSession session = request.getSession();
        // 判断是否登录
        if (session.getAttribute(SessionConstant.SESSION_USER_LOGIN_ACCOUNT_ATTRIBUTE) == null) {
//            // 直接重定向到验证页面
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setHeader("Access-Control-Allow-Credentials", "true");
            httpResponse.setHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
            //UTF-8编码
            httpResponse.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=utf-8");
            jsonObject.put("status", "9999");
            jsonObject.put("msg", "校验失败");
            String json = JSON.toJSONString(jsonObject);
            httpResponse.getWriter().print(json);
            return false;
        } else {
            // 成功验证
            return true;
        }
    }


}
