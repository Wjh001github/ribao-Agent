package com.bisp.base.annotation;

import java.lang.annotation.*;

/**
 * @Author duanxp@asiainfo.com
 * @Description // 记录接口服务日志
 * @Date 17:08 2021/10/15
 * @Param
 * @return
 **/
@Target({ ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RemoteLog {
    /**
     * 日志类型
     */
    public String type() default "";
}
