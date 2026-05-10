package com.verifip.sdk;

import com.verifip.sdk.exceptions.*;
import com.verifip.sdk.models.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Client for the VerifIP IP fraud scoring API.
 *
 * <p>Create an instance directly or use {@link VerifIPClientBuilder}:
 *
 * <pre>{@code
 * VerifIPClient client = new VerifIPClient("vip_your_key");
 * CheckResponse result = client.check("185.220.101.1");
 * System.out.println(result.getFraudScore());
 * }</pre>
 */
public class VerifIPClient implements AutoCloseable {

    private static final String VERSION = "0.1.0";
    private static final String USER_AGENT = "verifip-java/" + VERSION;
    private static final String DEFAULT_BASE_URL = "https://api.verifip.com";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final Set<Integer> RETRYABLE_STATUS_CODES = Set.of(429, 500, 502, 503, 504);

    private final String apiKey;
    private final String baseUrl;
    private final Duration timeout;
    private final int maxRetries;
    private final HttpClient httpClient;
    private volatile RateLimitInfo rateLimitInfo;

    /**
     * Create a client with default settings.
     *
     * @param apiKey your VerifIP API key (starts with "vip_")
     */
    public VerifIPClient(String apiKey) {
        this(apiKey, DEFAULT_BASE_URL, DEFAULT_TIMEOUT, DEFAULT_MAX_RETRIES);
    }

    /**
     * Create a client with custom settings. Prefer {@link VerifIPClientBuilder} for readability.
     *
     * @param apiKey     your VerifIP API key
     * @param baseUrl    API base URL
     * @param timeout    request timeout
     * @param maxRetries maximum retry attempts on 429/5xx
     */
    public VerifIPClient(String apiKey, String baseUrl, Duration timeout, int maxRetries) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalArgumentException("apiKey is required");
        }
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.timeout = timeout;
        this.maxRetries = maxRetries;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
    }

    /**
     * Check a single IP address for fraud risk.
     *
     * @param ip IPv4 or IPv6 address to check
     * @return CheckResponse with fraud score, threat flags, geo data, and signal breakdown
     * @throws InvalidRequestException  if the IP is malformed or reserved
     * @throws AuthenticationException  if the API key is invalid or disabled
     * @throws RateLimitException       if the daily limit is exceeded
     */
    public CheckResponse check(String ip) {
        if (ip == null || ip.isEmpty()) {
            throw new IllegalArgumentException("ip is required");
        }
        JSONObject data = request("GET", "/v1/check?ip=" + URLEncoder.encode(ip, StandardCharsets.UTF_8), null, true);
        return CheckResponse.fromJson(data);
    }

    /**
     * Check a single email address for risk.
     *
     * @param email email address to check
     * @return EmailResponse with risk score, validation flags, and signal breakdown
     * @throws InvalidRequestException  if the email is malformed
     * @throws AuthenticationException  if the API key is invalid or disabled
     * @throws RateLimitException       if the daily limit is exceeded
     */
    public EmailResponse checkEmail(String email) {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("email is required");
        }
        JSONObject data = request("GET", "/v1/check/email?email=" + URLEncoder.encode(email, StandardCharsets.UTF_8), null, true);
        return EmailResponse.fromJson(data);
    }

    /**
     * Check a phone number for risk.
     *
     * @param phone phone number to check
     * @return PhoneResponse with risk score, validation flags, and signal breakdown
     * @throws InvalidRequestException  if the phone number is malformed
     * @throws AuthenticationException  if the API key is invalid or disabled
     * @throws RateLimitException       if the daily limit is exceeded
     */
    public PhoneResponse checkPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            throw new IllegalArgumentException("phone is required");
        }
        JSONObject data = request("GET", "/v1/check/phone?phone=" + URLEncoder.encode(phone, StandardCharsets.UTF_8), null, true);
        return PhoneResponse.fromJson(data);
    }

    /**
     * Check a URL for reputation and threats.
     *
     * @param url URL to check
     * @return UrlResponse with risk score, threat flags, and signal breakdown
     * @throws InvalidRequestException  if the URL is malformed
     * @throws AuthenticationException  if the API key is invalid or disabled
     * @throws RateLimitException       if the daily limit is exceeded
     */
    public UrlResponse checkUrl(String url) {
        if (url == null || url.isEmpty()) {
            throw new IllegalArgumentException("url is required");
        }
        JSONObject data = request("GET", "/v1/check/url?url=" + URLEncoder.encode(url, StandardCharsets.UTF_8), null, true);
        return UrlResponse.fromJson(data);
    }

    /**
     * Perform a WHOIS lookup for an IP address.
     *
     * @param ip IPv4 or IPv6 address to look up
     * @return WhoisResponse with network, organization, and ASN details
     * @throws InvalidRequestException  if the IP is malformed
     * @throws AuthenticationException  if the API key is invalid or disabled
     * @throws RateLimitException       if the daily limit is exceeded
     */
    public WhoisResponse checkWhois(String ip) {
        if (ip == null || ip.isEmpty()) {
            throw new IllegalArgumentException("ip is required");
        }
        JSONObject data = request("GET", "/v1/whois?ip=" + URLEncoder.encode(ip, StandardCharsets.UTF_8), null, true);
        return WhoisResponse.fromJson(data);
    }

    /**
     * Report an IP address as fraudulent or legitimate.
     *
     * @param ip       IPv4 or IPv6 address to report
     * @param isFraud  whether the IP is fraudulent
     * @param category optional fraud category
     * @param comment  optional comment
     * @return ReportResponse with submission confirmation
     * @throws AuthenticationException  if the API key is invalid or disabled
     * @throws RateLimitException       if the daily limit is exceeded
     */
    public ReportResponse report(String ip, boolean isFraud, String category, String comment) {
        if (ip == null || ip.isEmpty()) {
            throw new IllegalArgumentException("ip is required");
        }
        JSONObject body = new JSONObject();
        body.put("ip", ip);
        body.put("is_fraud", isFraud);
        if (category != null && !category.isEmpty()) {
            body.put("category", category);
        }
        if (comment != null && !comment.isEmpty()) {
            body.put("comment", comment);
        }
        JSONObject data = request("POST", "/v1/report", body.toString(), true);
        return ReportResponse.fromJson(data);
    }

    /**
     * Run a unified risk assessment across multiple entity types.
     *
     * @param ip    optional IPv4 or IPv6 address
     * @param email optional email address
     * @param phone optional phone number
     * @param url   optional URL
     * @return AssessResponse with overall risk and per-entity results
     * @throws AuthenticationException  if the API key is invalid or disabled
     * @throws RateLimitException       if the daily limit is exceeded
     */
    public AssessResponse assess(String ip, String email, String phone, String url) {
        JSONObject body = new JSONObject();
        if (ip != null && !ip.isEmpty()) {
            body.put("ip", ip);
        }
        if (email != null && !email.isEmpty()) {
            body.put("email", email);
        }
        if (phone != null && !phone.isEmpty()) {
            body.put("phone", phone);
        }
        if (url != null && !url.isEmpty()) {
            body.put("url", url);
        }
        if (body.isEmpty()) {
            throw new IllegalArgumentException("At least one parameter (ip, email, phone, or url) is required");
        }
        JSONObject data = request("POST", "/v1/assess", body.toString(), true);
        return AssessResponse.fromJson(data);
    }

    /**
     * Check multiple IP addresses in a single request.
     *
     * <p>Requires Starter plan or higher. Maximum 100 IPs per request.
     *
     * @param ips list of IPv4/IPv6 addresses (1-100)
     * @return BatchResponse containing a list of CheckResponse objects
     */
    public BatchResponse checkBatch(List<String> ips) {
        if (ips == null || ips.isEmpty()) {
            throw new IllegalArgumentException("ips list is required and cannot be empty");
        }
        if (ips.size() > 100) {
            throw new IllegalArgumentException("Maximum 100 IPs per batch request");
        }
        JSONObject body = new JSONObject();
        body.put("ips", new JSONArray(ips));
        JSONObject data = request("POST", "/v1/check/batch", body.toString(), true);
        return BatchResponse.fromJson(data);
    }

    /**
     * Check API server health status. Does not require authentication.
     *
     * @return HealthResponse with server status information
     */
    public HealthResponse health() {
        JSONObject data = request("GET", "/health", null, false);
        return HealthResponse.fromJson(data);
    }

    /**
     * Get the most recently observed rate limit information, or null if no
     * rate-limited response has been received yet.
     */
    public RateLimitInfo getRateLimitInfo() {
        return rateLimitInfo;
    }

    @Override
    public void close() {
        // HttpClient does not need explicit cleanup in Java 11
    }

    @Override
    public String toString() {
        return String.format("VerifIPClient(baseUrl='%s')", baseUrl);
    }

    // ---- internal ----

    private JSONObject request(String method, String path, String body, boolean auth) {
        String url = baseUrl + path;
        Exception lastError = null;

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(timeout)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json");

            if (auth) {
                reqBuilder.header("Authorization", "Bearer " + apiKey);
            }

            if ("POST".equals(method) && body != null) {
                reqBuilder.header("Content-Type", "application/json");
                reqBuilder.POST(HttpRequest.BodyPublishers.ofString(body));
            } else {
                reqBuilder.GET();
            }

            HttpRequest httpRequest = reqBuilder.build();

            try {
                HttpResponse<String> response = httpClient.send(httpRequest,
                        HttpResponse.BodyHandlers.ofString());

                int status = response.statusCode();

                // Update rate limit info from headers
                RateLimitInfo rli = RateLimitInfo.fromHeaders(response.headers());
                if (rli != null) {
                    this.rateLimitInfo = rli;
                }

                if (status >= 200 && status < 300) {
                    String respBody = response.body();
                    return (respBody != null && !respBody.isEmpty())
                            ? new JSONObject(respBody)
                            : new JSONObject();
                }

                // Error response
                String respBody = response.body();
                JSONObject errorData = new JSONObject();
                try {
                    if (respBody != null && !respBody.isEmpty()) {
                        errorData = new JSONObject(respBody);
                    }
                } catch (Exception e) {
                    // ignore parse errors
                }

                String errorCode = errorData.optString("error", "");
                String message = errorData.optString("message", respBody != null ? respBody : "");
                Integer retryAfter = errorData.has("retry_after") ? errorData.getInt("retry_after") : null;

                VerifIPException err = makeError(status, errorCode, message, retryAfter);

                if (RETRYABLE_STATUS_CODES.contains(status) && attempt < maxRetries) {
                    lastError = err;
                    double delay = retryAfter != null ? retryAfter : 0.5 * Math.pow(2, attempt);
                    delay = Math.min(delay, 30.0);
                    delay += ThreadLocalRandom.current().nextDouble(0, 0.25 * delay);
                    sleep((long) (delay * 1000));
                    continue;
                }

                throw err;

            } catch (VerifIPException e) {
                throw e;
            } catch (IOException e) {
                lastError = new VerifIPException("Connection error: " + e.getMessage(), e);
                if (attempt < maxRetries) {
                    double delay = 0.5 * Math.pow(2, attempt);
                    sleep((long) (delay * 1000));
                    continue;
                }
                throw (VerifIPException) lastError;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new VerifIPException("Request interrupted", e);
            }
        }

        throw lastError instanceof VerifIPException
                ? (VerifIPException) lastError
                : new VerifIPException("Request failed after retries");
    }

    private static VerifIPException makeError(int status, String code, String message,
                                               Integer retryAfter) {
        if (status == 400) {
            return new InvalidRequestException(message, status, code, retryAfter);
        }
        if (status == 401 || status == 403) {
            return new AuthenticationException(message, status, code, retryAfter);
        }
        if (status == 429) {
            return new RateLimitException(message, status, code, retryAfter);
        }
        if (status >= 500) {
            return new ServerException(message, status, code, retryAfter);
        }
        return new VerifIPException(message, status, code, retryAfter);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
