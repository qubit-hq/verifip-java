package com.verifip.sdk.exceptions;

/**
 * Raised on 5xx server errors.
 */
public class ServerException extends VerifIPException {

    public ServerException(String message, int statusCode, String errorCode, Integer retryAfter) {
        super(message, statusCode, errorCode, retryAfter);
    }
}
