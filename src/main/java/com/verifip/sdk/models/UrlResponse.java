package com.verifip.sdk.models;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Response from a URL reputation check containing risk score, threat flags,
 * SSL info, and signal breakdown.
 */
public class UrlResponse {

    private final String requestId;
    private final String url;
    private final int riskScore;
    private final boolean phishing;
    private final boolean malware;
    private final String safeBrowsingThreat;
    private final boolean inPhishtank;
    private final boolean spamhausDbl;
    private final int domainAgeDays;
    private final boolean sslValid;
    private final String sslIssuer;
    private final Map<String, Integer> signalBreakdown;
    private final String error;

    private UrlResponse(Builder builder) {
        this.requestId = builder.requestId;
        this.url = builder.url;
        this.riskScore = builder.riskScore;
        this.phishing = builder.phishing;
        this.malware = builder.malware;
        this.safeBrowsingThreat = builder.safeBrowsingThreat;
        this.inPhishtank = builder.inPhishtank;
        this.spamhausDbl = builder.spamhausDbl;
        this.domainAgeDays = builder.domainAgeDays;
        this.sslValid = builder.sslValid;
        this.sslIssuer = builder.sslIssuer;
        this.signalBreakdown = builder.signalBreakdown != null
                ? Collections.unmodifiableMap(new HashMap<>(builder.signalBreakdown))
                : Collections.emptyMap();
        this.error = builder.error;
    }

    /**
     * Parse a UrlResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return a UrlResponse instance
     */
    public static UrlResponse fromJson(JSONObject json) {
        Builder builder = new Builder()
                .requestId(json.optString("request_id", ""))
                .url(json.optString("url", ""))
                .riskScore(json.optInt("risk_score", 0))
                .phishing(json.optBoolean("is_phishing", false))
                .malware(json.optBoolean("is_malware", false))
                .safeBrowsingThreat(json.optString("safe_browsing_threat", ""))
                .inPhishtank(json.optBoolean("in_phishtank", false))
                .spamhausDbl(json.optBoolean("spamhaus_dbl", false))
                .domainAgeDays(json.optInt("domain_age_days", 0))
                .sslValid(json.optBoolean("ssl_valid", false))
                .sslIssuer(json.optString("ssl_issuer", ""));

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
    public String getUrl() { return url; }
    public int getRiskScore() { return riskScore; }
    public boolean isPhishing() { return phishing; }
    public boolean isMalware() { return malware; }
    public String getSafeBrowsingThreat() { return safeBrowsingThreat; }
    public boolean isInPhishtank() { return inPhishtank; }
    public boolean isSpamhausDbl() { return spamhausDbl; }
    public int getDomainAgeDays() { return domainAgeDays; }
    public boolean isSslValid() { return sslValid; }
    public String getSslIssuer() { return sslIssuer; }
    public Map<String, Integer> getSignalBreakdown() { return signalBreakdown; }
    public String getError() { return error; }

    @Override
    public String toString() {
        return String.format("UrlResponse(url='%s', riskScore=%d, phishing=%s, malware=%s)",
                url, riskScore, phishing, malware);
    }

    /**
     * Builder for constructing UrlResponse instances.
     */
    public static class Builder {
        private String requestId = "";
        private String url = "";
        private int riskScore = 0;
        private boolean phishing = false;
        private boolean malware = false;
        private String safeBrowsingThreat = "";
        private boolean inPhishtank = false;
        private boolean spamhausDbl = false;
        private int domainAgeDays = 0;
        private boolean sslValid = false;
        private String sslIssuer = "";
        private Map<String, Integer> signalBreakdown = null;
        private String error = null;

        public Builder requestId(String requestId) { this.requestId = requestId; return this; }
        public Builder url(String url) { this.url = url; return this; }
        public Builder riskScore(int riskScore) { this.riskScore = riskScore; return this; }
        public Builder phishing(boolean phishing) { this.phishing = phishing; return this; }
        public Builder malware(boolean malware) { this.malware = malware; return this; }
        public Builder safeBrowsingThreat(String safeBrowsingThreat) { this.safeBrowsingThreat = safeBrowsingThreat; return this; }
        public Builder inPhishtank(boolean inPhishtank) { this.inPhishtank = inPhishtank; return this; }
        public Builder spamhausDbl(boolean spamhausDbl) { this.spamhausDbl = spamhausDbl; return this; }
        public Builder domainAgeDays(int domainAgeDays) { this.domainAgeDays = domainAgeDays; return this; }
        public Builder sslValid(boolean sslValid) { this.sslValid = sslValid; return this; }
        public Builder sslIssuer(String sslIssuer) { this.sslIssuer = sslIssuer; return this; }
        public Builder signalBreakdown(Map<String, Integer> signalBreakdown) { this.signalBreakdown = signalBreakdown; return this; }
        public Builder error(String error) { this.error = error; return this; }

        public UrlResponse build() {
            return new UrlResponse(this);
        }
    }
}
