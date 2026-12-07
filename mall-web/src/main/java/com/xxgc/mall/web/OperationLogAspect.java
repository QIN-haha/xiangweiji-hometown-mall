package com.xxgc.mall.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxgc.mall.common.UserContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 通过 AOP 统一记录写操作，输出到 logs/operation.log。
 *
 * @author 秦建业
 */
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger OPERATION_LOG = LoggerFactory.getLogger("OPERATION");

    @Resource
    private ObjectMapper objectMapper;

    @Around("@annotation(operationLog)")
    public Object record(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        String error = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            success = false;
            error = ex.getMessage();
            throw ex;
        } finally {
            write(joinPoint, operationLog, System.currentTimeMillis() - start, success, error);
        }
    }

    private void write(ProceedingJoinPoint joinPoint, OperationLog annotation, long elapsed,
                       boolean success, String error) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("action", annotation.value());
        entry.put("method", joinPoint.getSignature().toShortString());
        entry.put("userId", UserContext.getUserId());
        entry.put("role", UserContext.getRole());
        entry.put("elapsedMs", elapsed);
        entry.put("success", success);
        if (error != null) {
            entry.put("error", error);
        }
        HttpServletRequest request = currentRequest();
        if (request != null) {
            entry.put("uri", request.getRequestURI());
            entry.put("ip", request.getRemoteAddr());
        }
        entry.put("args", sanitize(joinPoint.getArgs()));
        try {
            OPERATION_LOG.info(objectMapper.writeValueAsString(entry));
        } catch (Exception ignored) {
            OPERATION_LOG.info("action={}, userId={}, success={}, elapsedMs={}",
                    annotation.value(), UserContext.getUserId(), success, elapsed);
        }
    }

    private String sanitize(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        try {
            String json = objectMapper.writeValueAsString(Arrays.asList(args));
            return json.replaceAll("(?i)(\\\"(password|oldPassword|newPassword)\\\"\\s*:\\s*)\\\"[^\\\"]*\\\"", "$1\"***\"");
        } catch (Exception ex) {
            return "[unserializable]";
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes) {
            return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        }
        return null;
    }
}
