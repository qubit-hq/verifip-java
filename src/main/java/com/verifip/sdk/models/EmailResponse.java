package com.verifip.sdk.models;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Response from an email risk check containing risk score, validation flags,
 * domain info, and signal breakdown.
 */
public class EmailResponse {

    private final String requestId;
    private final String email;
    private final int riskScore;
    private final boolean validSyntax;
    private final boolean mxFound;
    private final boolean disposable;
    private final boolean freeProvider;
    private final boolean roleBased;
    private final int domainAgeDays;
    private final String domain;
    private final Map<String, Integer> signalBreakdown;
    private final String error;

    private EmailResponse(Builder builder) {
        this.requestId = builder.requestId;
        this.email = builder.email;
        this.riskScore = builder.riskScore;
        this.validSyntax = builder.validSyntax;
        this.mxFound = builder.mxFound;
        this.disposable = builder.disposable;
        this.freeProvider = builder.freeProvider;
        this.roleBased = builder.roleBased;
        this.domainAgeDays = builder.domainAgeDays;
        this.domain = builder.domain;
        this.signalBreakdown = builder.signalBreakdown != null
                ? Collections.unmodifiableMap(new HashMap<>(builder.signalBreakdown))
                : Collections.emptyMap();
        this.error = builder.error;
    }

    /**
     * Parse an EmailResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return an EmailResponse instance
     */
    public static EmailResponse fromJson(JSONObject json) {
        Builder builder = new Builder()
                .requestId(json.optString("request_id", ""))
                .email(json.optString("email", ""))
                .riskScore(json.optInt("risk_score", 0))
                .validSyntax(json.optBoolean("valid_syntax", false))
                .mxFound(json.optBoolean("mx_found", false))
                .disposable(json.optBoolean("is_disposable", false))
                .freeProvider(json.optBoolean("is_free_provider", false))
                .roleBased(json.optBoolean("is_role_based", false))
                .domainAgeDays(json.optInt("domain_age_days", 0))
                .domain(json.optString("domain", ""));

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
    public String getEmail() { return email; }
    public int getRiskScore() { return riskScore; }
    public boolean isValidSyntax() { return validSyntax; }
    public boolean isMxFound() { return mxFound; }
    public boolean isDisposable() { return disposable; }
    public boolean isFreeProvider() { return freeProvider; }
    public boolean isRoleBased() { return roleBased; }
    public int getDomainAgeDays() { return domainAgeDays; }
    public String getDomain() { return domain; }
    public Map<String, Integer> getSignalBreakdown() { return signalBreakdown; }
    public String getError() { return error; }

    @Override
    public String toString() {
        return String.format("EmailResponse(email='%s', riskScore=%d, disposable=%s, freeProvider=%s)",
                email, riskScore, disposable, freeProvider);
    }

    /**
     * Builder for constructing EmailResponse instances.
     */
    public static class Builder {
        private String requestId = "";
        private String email = "";
        private int riskScore = 0;
        private boolean validSyntax = false;
        private boolean mxFound = false;
        private boolean disposable = false;
        private boolean freeProvider = false;
        private boolean roleBased = false;
        private int domainAgeDays = 0;
        private String domain = "";
        private Map<String, Integer> signalBreakdown = null;
        private String error = null;

        public Builder requestId(String requestId) { this.requestId = requestId; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder riskScore(int riskScore) { this.riskScore = riskScore; return this; }
        public Builder validSyntax(boolean validSyntax) { this.validSyntax = validSyntax; return this; }
        public Builder mxFound(boolean mxFound) { this.mxFound = mxFound; return this; }
        public Builder disposable(boolean disposable) { this.disposable = disposable; return this; }
        public Builder freeProvider(boolean freeProvider) { this.freeProvider = freeProvider; return this; }
        public Builder roleBased(boolean roleBased) { this.roleBased = roleBased; return this; }
        public Builder domainAgeDays(int domainAgeDays) { this.domainAgeDays = domainAgeDays; return this; }
        public Builder domain(String domain) { this.domain = domain; return this; }
        public Builder signalBreakdown(Map<String, Integer> signalBreakdown) { this.signalBreakdown = signalBreakdown; return this; }
        public Builder error(String error) { this.error = error; return this; }

        public EmailResponse build() {
            return new EmailResponse(this);
        }
    }
}
