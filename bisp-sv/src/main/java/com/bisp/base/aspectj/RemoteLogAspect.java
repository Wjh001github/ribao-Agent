package com.bisp.base.aspectj;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bisp.base.annotation.RemoteLog;
import com.bisp.cmcc.service.IRemoteService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;

/**
 * @Author duanxp@asiainfo.com
 * @Description // 接口服务调用 环绕通知。调用信息采集
 * @Date 16:30 2021/9/8
 * @Param
 * @return
 **/
@Aspect
@Component
public class RemoteLogAspect {
    private static transient Log log = LogFactory.getLog(RemoteLogAspect.class);

    @Autowired
    IRemoteService remoteService;

    /*
    * 配置织入点
    * */
    @Pointcut("@annotation(com.bisp.base.annotation.RemoteLog)")
    public void pointCut() throws UnsupportedOperationException {
    }

    // 环绕通知
    @Around(value = "pointCut()")
    public Object aroundServe(ProceedingJoinPoint pjp) {
        log.debug("~~~~~~~~~~aroundServe~~~~~~~~start");

        // 得到方法执行所需的参数  第一个参数必须为 JSONObject
        Object[] paramsArray = pjp.getArgs();
        JSONObject param = (JSONObject) paramsArray[0];

        Object retValue = "";
        // 开始时间
        long startTime = System.currentTimeMillis();
        param.put("invokeTime", DateUtil.format(new Date(startTime), "yyyyMMddHHmmss"));
        String isSuccess = "Y";
        try {
            // 执行具体方法 获得返回值
            retValue = pjp.proceed();

            // 记录返回值
            Object[] rtnArray = {retValue};
            String rtnString = argsArrayToString(rtnArray);
            log.debug("~~~~~~执行返回值：" + rtnString);
            param.put("OutReturn", substring(rtnString, 0, 4000));
        } catch (Throwable t) {
            // pjp.proceed(args)会报异常，必须用 Throwable t，因为Exception拦不住它
//            t.printStackTrace();
            log.debug(substring(getErrmessage(t), 0, 1000));
            param.put("exceptionMsg", substring(getErrmessage(t), 0, 1000));
            isSuccess = "N";
            throw new RuntimeException(t);
        } finally {
            // 方法处理结束时间 计算 执行时长，毫秒
            long endTime = System.currentTimeMillis();
            param.put("execMillis", endTime - startTime);
            param.put("isSuccess", isSuccess);

            remoteService.webIpuLogSave(param);
            log.debug("~~~~~~~~~~aroundServe~~~~~~~~end");
        }

        return retValue;
    }


    /**
     * 截取字符串
     *
     * @param str   字符串
     * @param start 开始
     * @param end   结束
     * @return 结果
     */
    private String substring(final String str, int start, int end) {
        if (str == null) {
            return "";
        }
        if (end < 0) {
            end = str.length() + end;
        }
        if (start < 0) {
            start = str.length() + start;
        }
        if (end > str.length()) {
            end = str.length();
        }
        if (start > end) {
            return "";
        }
        if (start < 0) {
            start = 0;
        }
        if (end < 0) {
            end = 0;
        }
        return str.substring(start, end);
    }

    /**
     * @return java.lang.String
     * @Author duanxp@asiainfo.com
     * @Description // 获得异常堆栈信息内容
     * @Date 10:31 2021/9/16
     * @Param [t]
     **/
    private String getErrmessage(Throwable t) {
        StringWriter stringWriter = new StringWriter();
        t.printStackTrace(new PrintWriter(stringWriter, true));
        return stringWriter.getBuffer().toString();
    }

    /**
     * 是否存在注解，如果存在就获取
     */
    private RemoteLog getAnnotation(JoinPoint joinPoint) throws Exception {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();
        if (method != null) {
            return method.getAnnotation(RemoteLog.class);
        }
        return null;
    }

    /**
     * 参数拼装
     */
    private String argsArrayToString(Object[] paramsArray) {
        StringBuilder params = new StringBuilder();
        if (paramsArray != null && paramsArray.length > 0) {
            for (int i = 0; i < paramsArray.length; i++) {
                if (ObjectUtil.isNotEmpty(paramsArray[i]) && !isFilterObject(paramsArray[i])) {
                    if (paramsArray[i] instanceof MultipartFile) {
                        MultipartFile file = (MultipartFile) paramsArray[i];

                        String fileName = file.getOriginalFilename();
                        params.append(fileName).append(" ");
                    } else {
                        Object jsonObj = JSON.toJSON(paramsArray[i]);
                        params.append(jsonObj.toString()).append(" ");
                    }
                }
            }
        }
        return params.toString().trim();
    }

    /**
     * 判断是否需要过滤的对象。
     *
     * @param o 对象信息。
     * @return 如果是需要过滤的对象，则返回true；否则返回false。
     */
    @SuppressWarnings("rawtypes")
    public boolean isFilterObject(final Object o) {
        Class<?> clazz = o.getClass();
        if (clazz.isArray()) {
            return clazz.getComponentType().isAssignableFrom(MultipartFile.class);
        } else if (Collection.class.isAssignableFrom(clazz)) {
            Collection collection = (Collection) o;
            for (Iterator iter = collection.iterator(); iter.hasNext(); ) {
                return iter.next() instanceof MultipartFile;
            }
        } else if (Map.class.isAssignableFrom(clazz)) {
            Map map = (Map) o;
            for (Iterator iter = map.entrySet().iterator(); iter.hasNext(); ) {
                Map.Entry entry = (Map.Entry) iter.next();
                return entry.getValue() instanceof MultipartFile;
            }
        }
        return o instanceof HttpServletRequest || o instanceof HttpServletResponse || o instanceof BindingResult;
    }

}
