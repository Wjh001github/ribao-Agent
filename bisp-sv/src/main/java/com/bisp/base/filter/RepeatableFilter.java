package com.bisp.base.filter;

import com.bisp.base.utils.StringUtil;
import org.springframework.http.MediaType;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * Repeatable 过滤器
 *

 */
public class RepeatableFilter implements Filter
{

    /*
    * Repeatable 过滤器
    * */
    @Override
    public void init(FilterConfig filterConfig) throws UnsupportedOperationException {

    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        ServletRequest requestWrapper = null;
        if (request instanceof HttpServletRequest
                && StringUtil.startsWithIgnoreCase(request.getContentType(), MediaType.APPLICATION_JSON_VALUE))
        {
            requestWrapper = new RepeatedlyRequestWrapper((HttpServletRequest) request, response);
        }
        if (null == requestWrapper)
        {
            chain.doFilter(request, response);
        }
        else
        {
            chain.doFilter(requestWrapper, response);
        }
    }

    /*
     * Repeatable 过滤器
     * */
    @Override
    public void destroy()throws UnsupportedOperationException {

    }
}
