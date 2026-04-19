package com.verifip.sdk;

import java.time.Duration;

/**
 * Builder for constructing {@link VerifIPClient} instances with custom configuration.
 *
 * <pre>{@code
 * VerifIPClient client = new VerifIPClientBuilder()
 *     .apiKey("vip_your_key")
 *     .timeout(Duration.ofSeconds(15))
 *     .maxRetries(5)
 *     .build();
 * }</pre>
 */
public class VerifIPClientBuilder {

    private String apiKey;
    private String baseUrl = "https://api.verifip.com";
    private Duration timeout = Duration.ofSeconds(30);
    private int maxRetries = 3;

    /**
     * Set the API key (required). Must start with "vip_".
     *
     * @param apiKey your VerifIP API key
     * @return this builder
     */
    public VerifIPClientBuilder apiKey(String apiKey) {
        this.apiKey = apiKey;
        return this;
    }

    /**
     * Set the API base URL. Defaults to "https://api.verifip.com".
     *
     * @param baseUrl the base URL for the API
     * @return this builder
     */
    public VerifIPClientBuilder baseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }

    /**
     * Set the request timeout. Defaults to 30 seconds.
     *
     * @param timeout the request timeout duration
     * @return this builder
     */
    public VerifIPClientBuilder timeout(Duration timeout) {
        this.timeout = timeout;
        return this;
    }

    /**
     * Set the maximum number of retry attempts on 429/5xx errors. Defaults to 3.
     *
     * @param maxRetries the maximum number of retries
     * @return this builder
     */
    public VerifIPClientBuilder maxRetries(int maxRetries) {
        if (maxRetries < 0) {
            throw new IllegalArgumentException("maxRetries must be non-negative");
        }
        this.maxRetries = maxRetries;
        return this;
    }

    /**
     * Build the {@link VerifIPClient} with the configured settings.
     *
     * @return a new VerifIPClient instance
     * @throws IllegalStateException if apiKey is not set
     */
    public VerifIPClient build() {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("apiKey is required");
        }
        return new VerifIPClient(apiKey, baseUrl, timeout, maxRetries);
    }
}
