package com.t47.anomaly.log;

import com.t47.anomaly.auth.CurrentUser;
import com.t47.anomaly.auth.LoginUser;
import com.t47.anomaly.entity.SysOperationLog;
import com.t47.anomaly.mapper.SysOperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 操作日志切面：拦截所有 Controller 方法，记录模块、方法、URI、耗时、成功/失败。
 *
 * <p>只记录"谁在什么时间调用了什么接口、耗时多少、是否成功"，
 * 不记录请求体，避免把密码、Token 写进日志。</p>
 *
 * <p>写日志本身失败不影响业务：捕获异常只打 warn。</p>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final SysOperationLogMapper logMapper;

    @Around("execution(* com.t47.anomaly.controller..*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        String errorMsg = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable t) {
            success = false;
            errorMsg = t.getClass().getSimpleName()
                    + (t.getMessage() == null ? "" : ": " + t.getMessage());
            throw t;
        } finally {
            try {
                save(joinPoint, System.currentTimeMillis() - start, success, errorMsg);
            } catch (Exception e) {
                log.warn("操作日志写入失败: {}", e.getMessage());
            }
        }
    }

    private void save(ProceedingJoinPoint joinPoint, long costMs, boolean success, String errorMsg) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String uri = request.getRequestURI();
        // 健康检查由容器探针高频调用，不记录，避免刷表
        if (!uri.startsWith("/api/") || "/api/health".equals(uri)) {
            return;
        }

        SysOperationLog entity = new SysOperationLog();
        LoginUser user = CurrentUser.get();
        entity.setUserId(user == null ? null : user.userId());
        entity.setModule(moduleOf(uri));
        entity.setAction(joinPoint.getSignature().getName());
        entity.setMethod(request.getMethod());
        entity.setUri(uri);
        entity.setIp(clientIp(request));
        entity.setCostMs((int) Math.min(costMs, Integer.MAX_VALUE));
        entity.setSuccess(success ? 1 : 0);
        entity.setErrorMsg(truncate(errorMsg, 500));
        entity.setCreatedAt(LocalDateTime.now());
        logMapper.insert(entity);
    }

    /** /api/orders/16/verify → ORDERS */
    private String moduleOf(String uri) {
        String[] parts = uri.split("/");
        return parts.length > 2 ? parts[2].toUpperCase() : "OTHER";
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() <= max ? text : text.substring(0, max);
    }
}
