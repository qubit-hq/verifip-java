package com.verifip.sdk.models;

import java.net.http.HttpHeaders;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

/**
 * Rate limit information parsed from API response headers.
 */
public class RateLimitInfo {

    private final int limit;
    private final int remaining;
    private final Instant reset;

    public RateLimitInfo(int limit, int remaining, Instant reset) {
        this.limit = limit;
        this.remaining = remaining;
        this.reset = reset;
    }

    /**
     * Maximum number of requests allowed in the current window.
     */
    public int getLimit() {
        return limit;
    }

    /**
     * Number of requests remaining in the current window.
     */
    public int getRemaining() {
        return remaining;
    }

    /**
     * Time at which the rate limit window resets, or null if not provided.
     */
    public Instant getReset() {
        return reset;
    }

    /**
     * Parse rate limit info from HTTP response headers.
     *
     * @param headers HTTP response headers
     * @return RateLimitInfo if rate limit headers are present, null otherwise
     */
    public static RateLimitInfo fromHeaders(HttpHeaders headers) {
        Optional<String> limitHeader = headers.firstValue("X-RateLimit-Limit")
                .or(() -> headers.firstValue("x-ratelimit-limit"));

        if (limitHeader.isEmpty()) {
            return null;
        }

        int limit;
        try {
            limit = Integer.parseInt(limitHeader.get());
        } catch (NumberFormatException e) {
            return null;
        }

        int remaining = headers.firstValue("X-RateLimit-Remaining")
                .or(() -> headers.firstValue("x-ratelimit-remaining"))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);

        Instant reset = headers.firstValue("X-RateLimit-Reset")
                .or(() -> headers.firstValue("x-ratelimit-reset"))
                .map(s -> {
                    try {
                        return Instant.ofEpochSecond(Long.parseLong(s));
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .orElse(null);

        return new RateLimitInfo(limit, remaining, reset);
    }

    /**
     * Parse rate limit info from a simple header map.
     *
     * @param headers map of header name to value
     * @return RateLimitInfo if rate limit headers are present, null otherwise
     */
    public static RateLimitInfo fromHeaderMap(Map<String, String> headers) {
        String limitStr = headers.getOrDefault("X-RateLimit-Limit",
                headers.get("x-ratelimit-limit"));

        if (limitStr == null) {
            return null;
        }

        int limit;
        try {
            limit = Integer.parseInt(limitStr);
        } catch (NumberFormatException e) {
            return null;
        }

        String remainingStr = headers.getOrDefault("X-RateLimit-Remaining",
                headers.getOrDefault("x-ratelimit-remaining", "0"));
        int remaining;
        try {
            remaining = Integer.parseInt(remainingStr);
        } catch (NumberFormatException e) {
            remaining = 0;
        }

        String resetStr = headers.getOrDefault("X-RateLimit-Reset",
                headers.get("x-ratelimit-reset"));
        Instant reset = null;
        if (resetStr != null) {
            try {
                reset = Instant.ofEpochSecond(Long.parseLong(resetStr));
            } catch (NumberFormatException e) {
                // ignore
            }
        }

        return new RateLimitInfo(limit, remaining, reset);
    }

    @Override
    public String toString() {
        return String.format("RateLimitInfo(limit=%d, remaining=%d, reset=%s)",
                limit, remaining, reset);
    }
}
