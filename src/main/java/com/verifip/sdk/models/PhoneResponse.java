package com.verifip.sdk.models;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Response from a phone number risk check containing risk score, validation flags,
 * carrier info, and signal breakdown.
 */
public class PhoneResponse {

    private final String requestId;
    private final String phone;
    private final int riskScore;
    private final boolean validFormat;
    private final String lineType;
    private final String carrier;
    private final String countryCode;
    private final boolean voip;
    private final Map<String, Integer> signalBreakdown;
    private final String error;

    private PhoneResponse(Builder builder) {
        this.requestId = builder.requestId;
        this.phone = builder.phone;
        this.riskScore = builder.riskScore;
        this.validFormat = builder.validFormat;
        this.lineType = builder.lineType;
        this.carrier = builder.carrier;
        this.countryCode = builder.countryCode;
        this.voip = builder.voip;
        this.signalBreakdown = builder.signalBreakdown != null
                ? Collections.unmodifiableMap(new HashMap<>(builder.signalBreakdown))
                : Collections.emptyMap();
        this.error = builder.error;
    }

    /**
     * Parse a PhoneResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return a PhoneResponse instance
     */
    public static PhoneResponse fromJson(JSONObject json) {
        Builder builder = new Builder()
                .requestId(json.optString("request_id", ""))
                .phone(json.optString("phone", ""))
                .riskScore(json.optInt("risk_score", 0))
                .validFormat(json.optBoolean("valid_format", false))
                .lineType(json.optString("line_type", ""))
                .carrier(json.optString("carrier", ""))
                .countryCode(json.optString("country_code", ""))
                .voip(json.optBoolean("is_voip", false));

        JSONObject signals = json.optJSONObject("signal_breakdown");
        if (signals != null) {
            Map<String, Integer> breakdown = new HashMap<>();
            for (String key : signals.keySet()) {
                breakdown.put(key, signals.optInt(key, 0));
            }
            builder.signalBreakdown(breakdown);
        }

        if (json.has("error") && !json.isNull("error")) {
            builder.error(json.getString("error"));
        }

        return builder.build();
    }

    public String getRequestId() { return requestId; }
    public String getPhone() { return phone; }
    public int getRiskScore() { return riskScore; }
    public boolean isValidFormat() { return validFormat; }
    public String getLineType() { return lineType; }
    public String getCarrier() { return carrier; }
    public String getCountryCode() { return countryCode; }
    public boolean isVoip() { return voip; }
    public Map<String, Integer> getSignalBreakdown() { return signalBreakdown; }
    public String getError() { return error; }

    @Override
    public String toString() {
        return String.format("PhoneResponse(phone='%s', riskScore=%d, voip=%s, lineType='%s')",
                phone, riskScore, voip, lineType);
    }

    /**
     * Builder for constructing PhoneResponse instances.
     */
    public static class Builder {
        private String requestId = "";
        private String phone = "";
        private int riskScore = 0;
        private boolean validFormat = false;
        private String lineType = "";
        private String carrier = "";
        private String countryCode = "";
        private boolean voip = false;
        private Map<String, Integer> signalBreakdown = null;
        private String error = null;

        public Builder requestId(String requestId) { this.requestId = requestId; return this; }
        public Builder phone(String phone) { this.phone = phone; return this; }
        public Builder riskScore(int riskScore) { this.riskScore = riskScore; return this; }
        public Builder validFormat(boolean validFormat) { this.validFormat = validFormat; return this; }
        public Builder lineType(String lineType) { this.lineType = lineType; return this; }
        public Builder carrier(String carrier) { this.carrier = carrier; return this; }
        public Builder countryCode(String countryCode) { this.countryCode = countryCode; return this; }
        public Builder voip(boolean voip) { this.voip = voip; return this; }
        public Builder signalBreakdown(Map<String, Integer> signalBreakdown) { this.signalBreakdown = signalBreakdown; return this; }
        public Builder error(String error) { this.error = error; return this; }

        public PhoneResponse build() {
            return new PhoneResponse(this);
        }
    }
}
