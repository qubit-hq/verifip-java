package com.verifip.sdk.exceptions;

/**
 * Base exception for all VerifIP API errors.
 */
public class VerifIPException extends RuntimeException {

    private final int statusCode;
    private final String errorCode;
    private final Integer retryAfter;

    public VerifIPException(String message) {
        this(message, 0, "", null);
    }

    public VerifIPException(String message, int statusCode, String errorCode, Integer retryAfter) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode != null ? errorCode : "";
        this.retryAfter = retryAfter;
    }

    public VerifIPException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.errorCode = "connection_error";
        this.retryAfter = null;
    }

    /**
     * HTTP status code from the API response, or 0 for connection errors.
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Machine-readable error code from the API response body.
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Suggested number of seconds to wait before retrying, or null if not provided.
     */
    public Integer getRetryAfter() {
        return retryAfter;
    }

    @Override
    public String toString() {
        return String.format("%s(statusCode=%d, errorCode='%s', message='%s')",
                getClass().getSimpleName(), statusCode, errorCode, getMessage());
    }
}
