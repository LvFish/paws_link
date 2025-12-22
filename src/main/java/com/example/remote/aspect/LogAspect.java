package com.example.remote.aspect;
import com.example.remote.utils.JsonUtil;
import com.example.remote.utils.LogUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.util.Arrays;

/**
 * 日志切面，自动记录Controller层请求日志
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger logger = LogUtils.getLogger(LogAspect.class);

    // 定义切点，拦截所有Controller方法
    @Pointcut("execution(* com.example.remote.controller..*(..))")
    public void webLog() {}

    // 方法执行前记录请求信息
    @Before("webLog()")
    public void doBefore(JoinPoint joinPoint) {
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();

            // 记录请求日志
            LogUtils.info(logger, "URL: {}", request.getRequestURL().toString());
            //LogUtils.info(logger, "HTTP_METHOD: {}", request.getMethod());
            //LogUtils.info(logger, "IP: {}", request.getRemoteAddr());
            LogUtils.info(logger, "CLASS_METHOD: {}", joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());
            LogUtils.info(logger, "ARGS: {}", Arrays.toString(joinPoint.getArgs()));
        }
    }

    // 方法执行后记录返回信息
    @AfterReturning(returning = "ret", pointcut = "webLog()")
    public void doAfterReturning(Object ret) throws IOException {
        LogUtils.info(logger, "RESPONSE: {}", JsonUtil.toJson(ret));
    }
}
