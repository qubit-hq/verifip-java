package com.verifip.sdk.models;

import org.json.JSONObject;

/**
 * Response from a fraud report submission.
 */
public class ReportResponse {

    private final String requestId;
    private final String status;
    private final String message;

    private ReportResponse(String requestId, String status, String message) {
        this.requestId = requestId;
        this.status = status;
        this.message = message;
    }

    /**
     * Parse a ReportResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return a ReportResponse instance
     */
    public static ReportResponse fromJson(JSONObject json) {
        return new ReportResponse(
                json.optString("request_id", ""),
                json.optString("status", ""),
                json.optString("message", "")
        );
    }

    public String getRequestId() { return requestId; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }

    @Override
    public String toString() {
        return String.format("ReportResponse(status='%s', message='%s')", status, message);
    }
}
