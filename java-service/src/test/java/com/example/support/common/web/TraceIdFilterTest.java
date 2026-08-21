package com.example.support.common.web;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class TraceIdFilterTest {
    @Test
    void keepsValidHeaderAndCleansMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Trace-Id", "trace-demo-001");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> assertEquals("trace-demo-001", response.getHeader("X-Trace-Id"));

        new TraceIdFilter().doFilter(request, response, chain);

        assertEquals("trace-demo-001", response.getHeader("X-Trace-Id"));
        assertNull(org.slf4j.MDC.get("traceId"));
    }

    @Test
    void replacesInvalidHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Trace-Id", "bad value");
        MockHttpServletResponse response = new MockHttpServletResponse();
        new TraceIdFilter().doFilter(request, response, (req, res) -> {});
        assertNotEquals("bad value", response.getHeader("X-Trace-Id"));
        assertTrue(TraceIdSupport.isValid(response.getHeader("X-Trace-Id")));
    }
}
