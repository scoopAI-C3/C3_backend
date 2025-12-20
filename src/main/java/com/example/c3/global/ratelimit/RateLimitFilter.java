package com.example.c3.global.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    // IP 기준 버킷 저장소
    private final Map<String, Bucket> observeBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> analyzeBuckets = new ConcurrentHashMap<>();

    // sessionId 기준 버킷 저장소
    private final Map<String, Bucket> sessionObserveBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> sessionAnalyzeBuckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // Rate Limiting 대상 API 확인
        if ("POST".equalsIgnoreCase(method)) {
            String clientIp = getClientIp(request);
            String sessionId = extractSessionId(request);
            String key = sessionId != null ? sessionId : clientIp;

            if (path.equals("/api/session/observe")) {
                Bucket bucket = getOrCreateObserveBucket(key, sessionId != null);
                if (!bucket.tryConsume(1)) {
                    sendRateLimitResponse(response, "observe", 30);
                    return;
                }
            } else if (path.equals("/api/session/analyze")) {
                Bucket bucket = getOrCreateAnalyzeBucket(key, sessionId != null);
                if (!bucket.tryConsume(1)) {
                    sendRateLimitResponse(response, "analyze", 5);
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }

    private String extractSessionId(HttpServletRequest request) {
        // 헤더에서 sessionId 추출 시도
        String sessionId = request.getHeader("X-Session-Id");
        if (sessionId != null && !sessionId.isEmpty()) {
            return sessionId;
        }
        return null;
    }

    // observe: 30 req/min
    private Bucket getOrCreateObserveBucket(String key, boolean isSessionBased) {
        Map<String, Bucket> buckets = isSessionBased ? sessionObserveBuckets : observeBuckets;
        return buckets.computeIfAbsent(key, k -> createObserveBucket());
    }

    private Bucket createObserveBucket() {
        Bandwidth limit = Bandwidth.classic(30, Refill.intervally(30, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(limit).build();
    }

    // analyze: 5 req/min
    private Bucket getOrCreateAnalyzeBucket(String key, boolean isSessionBased) {
        Map<String, Bucket> buckets = isSessionBased ? sessionAnalyzeBuckets : analyzeBuckets;
        return buckets.computeIfAbsent(key, k -> createAnalyzeBucket());
    }

    private Bucket createAnalyzeBucket() {
        Bandwidth limit = Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(limit).build();
    }

    private void sendRateLimitResponse(HttpServletResponse response, String endpoint, int limit) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
                "{\"isSuccess\":false,\"code\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"%s API 호출 한도 초과 (%d req/min)\"}",
                endpoint, limit
        ));
        log.warn("Rate limit exceeded for {} endpoint", endpoint);
    }
}
