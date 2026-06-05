package com.bisp.cmcc.filter;

import com.bisp.base.filter.RepeatableFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;

/**
 * Filter配置
 */
@Configuration
public class FilterConfig {

    @Bean
    public Filter SessionFilter() {
        return new SessionFilter();
    }


    @SuppressWarnings({"rawtypes", "unchecked"})
    @Bean
    public FilterRegistrationBean sessionFilterRegistration() {
        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setFilter(this.SessionFilter());
        registration.addUrlPatterns("/ABC");
        registration.setName("sessionFilter");
        registration.setOrder(0);
        return registration;
    }

}
