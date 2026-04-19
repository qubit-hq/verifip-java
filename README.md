# VerifIP Java SDK

Official Java SDK for the [VerifIP](https://verifip.com) IP fraud scoring API.

Requires **Java 11+**. Zero transitive dependencies beyond `org.json:json`.

## Installation

### Maven

```xml
<dependency>
    <groupId>com.verifip</groupId>
    <artifactId>verifip-sdk</artifactId>
    <version>0.1.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'com.verifip:verifip-sdk:0.1.0'
```

## Quick Start

```java
import com.verifip.sdk.VerifIPClient;
import com.verifip.sdk.models.CheckResponse;

VerifIPClient client = new VerifIPClient("vip_your_key");
CheckResponse result = client.check("185.220.101.1");

System.out.println(result.getFraudScore());  // 0-100
System.out.println(result.isVpn());          // true/false
System.out.println(result.getCountryCode()); // "DE"
```

## Configuration

Use `VerifIPClientBuilder` for full control:

```java
import com.verifip.sdk.VerifIPClient;
import com.verifip.sdk.VerifIPClientBuilder;
import java.time.Duration;

VerifIPClient client = new VerifIPClientBuilder()
    .apiKey("vip_your_key")
    .baseUrl("https://api.verifip.com")  // optional
    .timeout(Duration.ofSeconds(15))      // default: 30s
    .maxRetries(5)                        // default: 3
    .build();
```

## Methods

### `check(String ip)` - Single IP Check

```java
CheckResponse result = client.check("185.220.101.1");

result.getRequestId();       // unique request ID
result.getIp();              // queried IP
result.getFraudScore();      // 0-100 risk score
result.isProxy();            // proxy detected
result.isVpn();              // VPN detected
result.isTor();              // Tor exit node
result.isDatacenter();       // datacenter IP
result.getCountryCode();     // "US", "DE", etc.
result.getCountryName();     // "United States", etc.
result.getRegion();          // state/province
result.getCity();            // city name
result.getIsp();             // ISP name
result.getAsn();             // AS number
result.getConnectionType();  // "residential", "datacenter", etc.
result.getHostname();        // reverse DNS hostname
result.getSignalBreakdown(); // Map<String, Integer> of signal scores
result.getError();           // error message if check failed, null otherwise
```

### `checkBatch(List<String> ips)` - Batch Check

Check up to 100 IPs in a single request (Starter plan or higher):

```java
import java.util.Arrays;

BatchResponse batch = client.checkBatch(Arrays.asList(
    "8.8.8.8", "1.1.1.1", "185.220.101.1"
));

for (CheckResponse r : batch.getResults()) {
    System.out.printf("%s -> score=%d%n", r.getIp(), r.getFraudScore());
}
```

### `health()` - Health Check

Check API server status (no authentication required):

```java
HealthResponse health = client.health();
System.out.println(health.getStatus());        // "ok"
System.out.println(health.getVersion());       // API version
System.out.println(health.getUptimeSeconds()); // server uptime
```

### Rate Limit Info

After any API call, inspect the most recent rate limit headers:

```java
RateLimitInfo rateLimit = client.getRateLimitInfo();
if (rateLimit != null) {
    System.out.println(rateLimit.getLimit());     // max requests
    System.out.println(rateLimit.getRemaining()); // remaining
    System.out.println(rateLimit.getReset());     // reset time (Instant)
}
```

## Error Handling

All exceptions extend `VerifIPException` (which extends `RuntimeException`):

| Exception | HTTP Status | When |
|---|---|---|
| `AuthenticationException` | 401, 403 | Invalid or disabled API key |
| `RateLimitException` | 429 | Daily request limit exceeded |
| `InvalidRequestException` | 400 | Malformed IP, bad request body |
| `ServerException` | 5xx | Server-side errors |

```java
import com.verifip.sdk.exceptions.*;

try {
    CheckResponse result = client.check("185.220.101.1");
} catch (AuthenticationException e) {
    System.err.println("Bad API key: " + e.getMessage());
} catch (RateLimitException e) {
    System.err.println("Rate limited, retry after: " + e.getRetryAfter() + "s");
} catch (InvalidRequestException e) {
    System.err.println("Bad request: " + e.getMessage());
} catch (ServerException e) {
    System.err.println("Server error: " + e.getStatusCode());
} catch (VerifIPException e) {
    System.err.println("API error: " + e.getMessage());
}
```

All exceptions expose:
- `getStatusCode()` - HTTP status code (0 for connection errors)
- `getErrorCode()` - machine-readable error code
- `getRetryAfter()` - seconds to wait before retrying (may be null)

## Automatic Retries

The SDK automatically retries on 429 and 5xx errors with exponential backoff and jitter. Configure with `maxRetries` (default 3, set to 0 to disable).

## Thread Safety

`VerifIPClient` is thread-safe and can be shared across threads. A single instance should be reused for the lifetime of your application.

## License

MIT
