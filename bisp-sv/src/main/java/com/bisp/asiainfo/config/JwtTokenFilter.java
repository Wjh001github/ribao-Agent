package com.bisp.asiainfo.config;

import cn.hutool.core.text.CharSequenceUtil;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.service.impl.MyUserDetailsService;
import com.bisp.asiainfo.util.TokenUtils;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.beans.factory.annotation.Value;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {


    @Autowired
    private MyUserDetailsService userDetailsService;
    @Autowired
    private EmployeeDao employeeDao;

    @Value("${ribao.assistant.api-key:}")
    private String assistantApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestURI = request.getRequestURI();

        if (requestURI.contains("/doLogin/")) {
            chain.doFilter(request, response);
            return;
        }

        if (AssistantAuth.isAssistantPath(requestURI)) {
            String key = request.getHeader("X-Ribao-Assistant-Key");
            if (!AssistantAuth.isValidKey(assistantApiKey, key)) {
                AssistantAuth.writeForbidden(response, "助手密钥无效");
                return;
            }
            chain.doFilter(request, response);
            return;
        }
        try {
            // 校验 token
            String token = request.getHeader("Authorization");

            if (CharSequenceUtil.isBlank(token)) {
                throw new Exception("Token不能为空");
            }

            //获取token中的ntNumber
            String ntNumber;
            try {
                Claims claims = TokenUtils.validateToken(token);
                ntNumber = claims.get("ntNumber").toString();
            } catch (Exception e) {
                throw new Exception("用户登录状态已过期，请重新登录");
            }
            //根据token中的userId查询数据库
            List<Employee> employees = employeeDao.selectByNt(ntNumber);
            if (employees == null || employees.size() == 0) {
                throw new Exception("用户不存在，请重新登录");
            }
            if (employees.size() != 1){
                throw new Exception("用户信息异常，请联系管理员");
            }
            UserInfo.setCurrentUser(employees.get(0)); // 存储用户信息

            UserDetails userDetails = userDetailsService.loadUserByUsername(ntNumber);
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            // 记录解析失败的日志
//            System.err.println("Token 解析失败: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.print(new ObjectMapper().writeValueAsString(AjaxResult.error(400, e.getMessage())));
            out.flush();
            return;
        }
        chain.doFilter(request, response);
    }
}
