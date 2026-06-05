package com.bisp.cmcc.filter;

import com.bisp.cmcc.service.IRemoteService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;
import java.util.Map;

public class SessionFilter implements Filter {

    @Autowired
    IRemoteService remoteService;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res,
                         FilterChain chain) throws IOException, ServletException {

        String strToken = req.getParameter("token");
        if (strToken == null || strToken.equals("null") || strToken.equals("undefined")) {
            strToken = "";
        }
        String strAppId = req.getParameter("appId");
        if (strAppId == null || strAppId.equals("null") || strAppId.equals("undefined")) {
            strAppId = "";
        }
        if (strToken.equals("") && strAppId.equals("")) {

        }
        if (!strToken.equals("") && !strAppId.equals("")) {
            // Map operatorMap = SsoUtil.check(strAppId, strToken);
            Map operatorMap = remoteService.ssoCheck(strAppId, strToken);
//            System.out.println("strToken===" + strToken);
//            System.out.println("strAppId===" + strAppId);
//            System.out.println("operatorMap===" + operatorMap);
            req.setAttribute("operatorMap", operatorMap);
        }
        chain.doFilter(req, res);
    }

    /*
    * Session拦截器的destroy方法
    * */
    @Override
    public void destroy() throws UnsupportedOperationException {

    }

    /*
     * Session拦截器的init方法
     * */
    @Override
    public void init(FilterConfig arg0) throws UnsupportedOperationException {

    }

}
