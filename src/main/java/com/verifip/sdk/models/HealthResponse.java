package com.verifip.sdk.models;

import org.json.JSONObject;

/**
 * Response from the health check endpoint.
 */
public class HealthResponse {

    private final String status;
    private final String version;
    private final String dataLoadedAt;
    private final String redis;
    private final String postgres;
    private final int uptimeSeconds;

    public HealthResponse(String status, String version, String dataLoadedAt,
                          String redis, String postgres, int uptimeSeconds) {
        this.status = status;
        this.version = version;
        this.dataLoadedAt = dataLoadedAt;
        this.redis = redis;
        this.postgres = postgres;
        this.uptimeSeconds = uptimeSeconds;
    }

    /**
     * Parse a HealthResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return a HealthResponse instance
     */
    public static HealthResponse fromJson(JSONObject json) {
        return new HealthResponse(
                json.optString("status", ""),
                json.optString("version", ""),
                json.optString("data_loaded_at", ""),
                json.optString("redis", ""),
                json.optString("postgres", ""),
                json.optInt("uptime_seconds", 0)
        );
    }

    public String getStatus() {
        return status;
    }

    public String getVersion() {
        return version;
    }

    public String getDataLoadedAt() {
        return dataLoadedAt;
    }

    public String getRedis() {
        return redis;
    }

    public String getPostgres() {
        return postgres;
    }

    public int getUptimeSeconds() {
        return uptimeSeconds;
    }

    @Override
    public String toString() {
        return String.format("HealthResponse(status='%s', version='%s', uptime=%d)",
                status, version, uptimeSeconds);
    }
}
