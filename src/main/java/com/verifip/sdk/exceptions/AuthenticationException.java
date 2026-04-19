package com.verifip.sdk.exceptions;

/**
 * Raised on 401 (invalid API key) or 403 (key disabled).
 */
public class AuthenticationException extends VerifIPException {

    public AuthenticationException(String message, int statusCode, String errorCode, Integer retryAfter) {
        super(message, statusCode, errorCode, retryAfter);
    }
}
