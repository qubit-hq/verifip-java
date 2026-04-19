package com.verifip.sdk.exceptions;

/**
 * Raised on 400 (invalid IP, bad request body).
 */
public class InvalidRequestException extends VerifIPException {

    public InvalidRequestException(String message, int statusCode, String errorCode, Integer retryAfter) {
        super(message, statusCode, errorCode, retryAfter);
    }
}
