//package com.bisp.asiainfo.util;
//
//import cn.hutool.core.text.CharSequenceUtil;
//import com.bisp.asiainfo.dao.EmployeeDao;
//import com.bisp.asiainfo.entity.Employee;
//import io.jsonwebtoken.Claims;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.web.method.HandlerMethod;
//import org.springframework.web.servlet.HandlerInterceptor;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import java.util.List;
//
///**
// * @author
// * @date
// * @description: 获取token并验证
// */
//@Component
//public class JwtInterceptor implements HandlerInterceptor {
//    @Autowired
//    EmployeeDao employeeDao;
//
//    @Override
//    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        try {
//            // 逻辑前置了，暂时用不到
//            return true;
//        }catch (Exception e){
//            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
//            response.setContentType("application/json;charset=UTF-8");
//            response.getWriter().write("{\n" +
//                    "    \"msg\": \""+e.getMessage()+"\",\n" +
//                    "    \"code\": 403,\n" +
//                    "    \"data\": null\n" +
//                    "}");
//            return false;
//        }
//    }
//}