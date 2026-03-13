package com.recruitment.system.common.config;

import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.context.TraceContextHolder;
import com.recruitment.system.common.context.UserContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TenantUserInterceptorTest {

    private final TenantUserInterceptor interceptor = new TenantUserInterceptor();

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
        UserContextHolder.clear();
        TraceContextHolder.clear();
    }

    @Test
    void shouldSetTenantUserAndTraceFromHeaders() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader(TenantUserInterceptor.TENANT_HEADER, "1001");
        request.addHeader(TenantUserInterceptor.USER_HEADER, "u001");
        request.addHeader(TenantUserInterceptor.TRACE_HEADER, "trace-abc");

        interceptor.preHandle(request, response, new Object());

        Assertions.assertEquals(1001L, TenantContextHolder.getTenantId());
        Assertions.assertEquals("u001", UserContextHolder.getUserId());
        Assertions.assertEquals("trace-abc", TraceContextHolder.getTraceId());
        Assertions.assertEquals("trace-abc", response.getHeader(TenantUserInterceptor.TRACE_HEADER));
    }

    @Test
    void shouldGenerateTraceAndClearContextAfterCompletion() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, new Object());

        Assertions.assertNull(TenantContextHolder.getTenantId());
        Assertions.assertNotNull(TraceContextHolder.getTraceId());
        Assertions.assertFalse(response.getHeader(TenantUserInterceptor.TRACE_HEADER).isBlank());

        interceptor.afterCompletion(request, response, new Object(), null);

        Assertions.assertNull(TenantContextHolder.getTenantId());
        Assertions.assertNull(UserContextHolder.getUserId());
        Assertions.assertNull(TraceContextHolder.getTraceId());
    }
}

