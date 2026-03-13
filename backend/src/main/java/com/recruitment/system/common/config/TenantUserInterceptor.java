package com.recruitment.system.common.config;

import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.context.TraceContextHolder;
import com.recruitment.system.common.context.UserContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

@Component
public class TenantUserInterceptor implements HandlerInterceptor {

    public static final String TENANT_HEADER = "X-Tenant-Id";
    public static final String USER_HEADER = "X-User-Id";
    public static final String TRACE_HEADER = "X-Trace-Id";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String tenantId = request.getHeader(TENANT_HEADER);
        if (tenantId != null && !tenantId.isBlank()) {
            try {
                TenantContextHolder.setTenantId(Long.parseLong(tenantId));
            } catch (NumberFormatException ignore) {
                TenantContextHolder.clear();
            }
        }
        String userId = request.getHeader(USER_HEADER);
        if (userId != null && !userId.isBlank()) {
            UserContextHolder.setUserId(userId);
        }

        String traceId = request.getHeader(TRACE_HEADER);
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        TraceContextHolder.setTraceId(traceId);
        response.setHeader(TRACE_HEADER, traceId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContextHolder.clear();
        UserContextHolder.clear();
        TraceContextHolder.clear();
    }
}
