package com.bisp.common.config;

import com.bisp.cmcc.interceptor.UserSsoInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 注册拦截器
 *
 * @author zty
 */
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Resource
    private UserSsoInterceptor userSsoInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 拦截目录
        List<String> includePathLists = new ArrayList<>();
        includePathLists.add("/abc");
        // 例外目录
        List<String> excludePathLists = new ArrayList<>();
        excludePathLists.add("/hzsSso/**");
        excludePathLists.add("/ca/**");
        excludePathLists.add("/system/**");
        //添加对用户是否登录的拦截器，并添加过滤项、排除项
        registry.addInterceptor(userSsoInterceptor)
                // 拦截全部目录
                .addPathPatterns(includePathLists)
                //设置拦截
                // .addPathPatterns(includePathLists)
                //排除拦截
                .excludePathPatterns(excludePathLists);
    }

}


