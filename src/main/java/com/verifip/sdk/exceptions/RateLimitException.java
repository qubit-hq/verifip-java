package com.verifip.sdk.exceptions;

/**
 * Raised on 429 (rate limit exceeded). Check {@link #getRetryAfter()} for wait time.
 */
public class RateLimitException extends VerifIPException {

    public RateLimitException(String message, int statusCode, String errorCode, Integer retryAfter) {
        super(message, statusCode, errorCode, retryAfter);
    }
}
