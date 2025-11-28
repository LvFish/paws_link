package com.example.remote.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogUtils {
    /**
     * 获取Logger实例
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    /**
     * 打印带参数的INFO日志
     */
    public static void info(Logger logger, String message, Object... params) {
        if (logger.isInfoEnabled()) {
            logger.info(message, params);
        }
    }

    /**
     * 打印带参数的DEBUG日志
     */
    public static void debug(Logger logger, String message, Object... params) {
        if (logger.isDebugEnabled()) {
            logger.debug(message, params);
        }
    }

    /**
     * 打印带参数的WARN日志
     */
    public static void warn(Logger logger, String message, Object... params) {
        if (logger.isWarnEnabled()) {
            logger.warn(message, params);
        }
    }

    /**
     * 打印带异常的ERROR日志
     */
    public static void error(Logger logger, String message, Throwable throwable) {
        if (logger.isErrorEnabled()) {
            logger.error(message, throwable);
        }
    }

    /**
     * 打印带参数和异常的ERROR日志
     */
    public static void error(Logger logger, String message, Throwable throwable, Object... params) {
        if (logger.isErrorEnabled()) {
            logger.error(message, params, throwable);
        }
    }

}
