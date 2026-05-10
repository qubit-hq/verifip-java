package com.verifip.sdk.models;

import org.json.JSONObject;

/**
 * Response from a unified risk assessment containing per-entity results.
 */
public class AssessResponse {

    private final String requestId;
    private final int overallRisk;
    private final CheckResponse ip;
    private final EmailResponse email;
    private final PhoneResponse phone;
    private final UrlResponse url;

    private AssessResponse(String requestId, int overallRisk, CheckResponse ip,
                           EmailResponse email, PhoneResponse phone, UrlResponse url) {
        this.requestId = requestId;
        this.overallRisk = overallRisk;
        this.ip = ip;
        this.email = email;
        this.phone = phone;
        this.url = url;
    }

    /**
     * Parse an AssessResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return an AssessResponse instance
     */
    public static AssessResponse fromJson(JSONObject json) {
        CheckResponse ipResult = null;
        if (json.has("ip") && !json.isNull("ip")) {
            ipResult = CheckResponse.fromJson(json.getJSONObject("ip"));
        }

        EmailResponse emailResult = null;
        if (json.has("email") && !json.isNull("email")) {
            emailResult = EmailResponse.fromJson(json.getJSONObject("email"));
        }

        PhoneResponse phoneResult = null;
        if (json.has("phone") && !json.isNull("phone")) {
            phoneResult = PhoneResponse.fromJson(json.getJSONObject("phone"));
        }

        UrlResponse urlResult = null;
        if (json.has("url") && !json.isNull("url")) {
            urlResult = UrlResponse.fromJson(json.getJSONObject("url"));
        }

        return new AssessResponse(
                json.optString("request_id", ""),
                json.optInt("overall_risk", 0),
                ipResult,
                emailResult,
                phoneResult,
                urlResult
        );
    }

    public String getRequestId() { return requestId; }
    public int getOverallRisk() { return overallRisk; }
    public CheckResponse getIp() { return ip; }
    public EmailResponse getEmail() { return email; }
    public PhoneResponse getPhone() { return phone; }
    public UrlResponse getUrl() { return url; }

    @Override
    public String toString() {
        return String.format("AssessResponse(overallRisk=%d, ip=%s, email=%s, phone=%s, url=%s)",
                overallRisk, ip != null, email != null, phone != null, url != null);
    }
}
