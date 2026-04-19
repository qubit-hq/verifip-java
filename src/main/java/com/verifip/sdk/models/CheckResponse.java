package com.verifip.sdk.models;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Response from a single IP check containing fraud score, threat flags,
 * geolocation data, and signal breakdown.
 */
public class CheckResponse {

    private final String requestId;
    private final String ip;
    private final int fraudScore;
    private final boolean proxy;
    private final boolean vpn;
    private final boolean tor;
    private final boolean datacenter;
    private final String countryCode;
    private final String countryName;
    private final String region;
    private final String city;
    private final String isp;
    private final int asn;
    private final String connectionType;
    private final String hostname;
    private final Map<String, Integer> signalBreakdown;
    private final String error;

    private CheckResponse(Builder builder) {
        this.requestId = builder.requestId;
        this.ip = builder.ip;
        this.fraudScore = builder.fraudScore;
        this.proxy = builder.proxy;
        this.vpn = builder.vpn;
        this.tor = builder.tor;
        this.datacenter = builder.datacenter;
        this.countryCode = builder.countryCode;
        this.countryName = builder.countryName;
        this.region = builder.region;
        this.city = builder.city;
        this.isp = builder.isp;
        this.asn = builder.asn;
        this.connectionType = builder.connectionType;
        this.hostname = builder.hostname;
        this.signalBreakdown = builder.signalBreakdown != null
                ? Collections.unmodifiableMap(new HashMap<>(builder.signalBreakdown))
                : Collections.emptyMap();
        this.error = builder.error;
    }

    /**
     * Parse a CheckResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return a CheckResponse instance
     */
    public static CheckResponse fromJson(JSONObject json) {
        Builder builder = new Builder()
                .requestId(json.optString("request_id", ""))
                .ip(json.optString("ip", ""))
                .fraudScore(json.optInt("fraud_score", 0))
                .proxy(json.optBoolean("is_proxy", false))
                .vpn(json.optBoolean("is_vpn", false))
                .tor(json.optBoolean("is_tor", false))
                .datacenter(json.optBoolean("is_datacenter", false))
                .countryCode(json.optString("country_code", ""))
                .countryName(json.optString("country_name", ""))
                .region(json.optString("region", ""))
                .city(json.optString("city", ""))
                .isp(json.optString("isp", ""))
                .asn(json.optInt("asn", 0))
                .connectionType(json.optString("connection_type", ""))
                .hostname(json.optString("hostname", ""));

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

    public String getRequestId() {
        return requestId;
    }

    public String getIp() {
        return ip;
    }

    public int getFraudScore() {
        return fraudScore;
    }

    public boolean isProxy() {
        return proxy;
    }

    public boolean isVpn() {
        return vpn;
    }

    public boolean isTor() {
        return tor;
    }

    public boolean isDatacenter() {
        return datacenter;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getCountryName() {
        return countryName;
    }

    public String getRegion() {
        return region;
    }

    public String getCity() {
        return city;
    }

    public String getIsp() {
        return isp;
    }

    public int getAsn() {
        return asn;
    }

    public String getConnectionType() {
        return connectionType;
    }

    public String getHostname() {
        return hostname;
    }

    public Map<String, Integer> getSignalBreakdown() {
        return signalBreakdown;
    }

    public String getError() {
        return error;
    }

    @Override
    public String toString() {
        return String.format("CheckResponse(ip='%s', fraudScore=%d, proxy=%s, vpn=%s, tor=%s, datacenter=%s, country='%s')",
                ip, fraudScore, proxy, vpn, tor, datacenter, countryCode);
    }

    /**
     * Builder for constructing CheckResponse instances.
     */
    public static class Builder {
        private String requestId = "";
        private String ip = "";
        private int fraudScore = 0;
        private boolean proxy = false;
        private boolean vpn = false;
        private boolean tor = false;
        private boolean datacenter = false;
        private String countryCode = "";
        private String countryName = "";
        private String region = "";
        private String city = "";
        private String isp = "";
        private int asn = 0;
        private String connectionType = "";
        private String hostname = "";
        private Map<String, Integer> signalBreakdown = null;
        private String error = null;

        public Builder requestId(String requestId) { this.requestId = requestId; return this; }
        public Builder ip(String ip) { this.ip = ip; return this; }
        public Builder fraudScore(int fraudScore) { this.fraudScore = fraudScore; return this; }
        public Builder proxy(boolean proxy) { this.proxy = proxy; return this; }
        public Builder vpn(boolean vpn) { this.vpn = vpn; return this; }
        public Builder tor(boolean tor) { this.tor = tor; return this; }
        public Builder datacenter(boolean datacenter) { this.datacenter = datacenter; return this; }
        public Builder countryCode(String countryCode) { this.countryCode = countryCode; return this; }
        public Builder countryName(String countryName) { this.countryName = countryName; return this; }
        public Builder region(String region) { this.region = region; return this; }
        public Builder city(String city) { this.city = city; return this; }
        public Builder isp(String isp) { this.isp = isp; return this; }
        public Builder asn(int asn) { this.asn = asn; return this; }
        public Builder connectionType(String connectionType) { this.connectionType = connectionType; return this; }
        public Builder hostname(String hostname) { this.hostname = hostname; return this; }
        public Builder signalBreakdown(Map<String, Integer> signalBreakdown) { this.signalBreakdown = signalBreakdown; return this; }
        public Builder error(String error) { this.error = error; return this; }

        public CheckResponse build() {
            return new CheckResponse(this);
        }
    }
}
