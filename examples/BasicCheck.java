import com.verifip.sdk.VerifIPClient;
import com.verifip.sdk.VerifIPClientBuilder;
import com.verifip.sdk.exceptions.AuthenticationException;
import com.verifip.sdk.exceptions.RateLimitException;
import com.verifip.sdk.exceptions.VerifIPException;
import com.verifip.sdk.models.BatchResponse;
import com.verifip.sdk.models.CheckResponse;
import com.verifip.sdk.models.HealthResponse;

import java.time.Duration;
import java.util.Arrays;

/**
 * Basic usage example for the VerifIP Java SDK.
 */
public class BasicCheck {

    public static void main(String[] args) {
        String apiKey = System.getenv("VERIFIP_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("Set VERIFIP_API_KEY environment variable");
            System.exit(1);
        }

        // Create client using builder
        VerifIPClient client = new VerifIPClientBuilder()
                .apiKey(apiKey)
                .timeout(Duration.ofSeconds(15))
                .maxRetries(3)
                .build();

        try {
            // Health check (no auth required)
            HealthResponse health = client.health();
            System.out.println("API Status: " + health.getStatus());
            System.out.println("API Version: " + health.getVersion());
            System.out.println();

            // Single IP check
            CheckResponse result = client.check("185.220.101.1");
            System.out.println("=== Single IP Check ===");
            System.out.println("IP: " + result.getIp());
            System.out.println("Fraud Score: " + result.getFraudScore());
            System.out.println("Is Proxy: " + result.isProxy());
            System.out.println("Is VPN: " + result.isVpn());
            System.out.println("Is Tor: " + result.isTor());
            System.out.println("Is Datacenter: " + result.isDatacenter());
            System.out.println("Country: " + result.getCountryName() + " (" + result.getCountryCode() + ")");
            System.out.println("City: " + result.getCity());
            System.out.println("ISP: " + result.getIsp());
            System.out.println("ASN: " + result.getAsn());
            System.out.println("Connection Type: " + result.getConnectionType());
            System.out.println("Signal Breakdown: " + result.getSignalBreakdown());
            System.out.println();

            // Rate limit info
            if (client.getRateLimitInfo() != null) {
                System.out.println("Rate Limit: " + client.getRateLimitInfo().getRemaining()
                        + "/" + client.getRateLimitInfo().getLimit() + " remaining");
            }

            // Batch check
            BatchResponse batch = client.checkBatch(Arrays.asList(
                    "8.8.8.8", "1.1.1.1", "185.220.101.1"));
            System.out.println("=== Batch Check ===");
            for (CheckResponse r : batch.getResults()) {
                System.out.printf("  %s -> score=%d, proxy=%s, vpn=%s%n",
                        r.getIp(), r.getFraudScore(), r.isProxy(), r.isVpn());
            }

        } catch (AuthenticationException e) {
            System.err.println("Authentication failed: " + e.getMessage());
        } catch (RateLimitException e) {
            System.err.println("Rate limited. Retry after: " + e.getRetryAfter() + "s");
        } catch (VerifIPException e) {
            System.err.println("API error (" + e.getStatusCode() + "): " + e.getMessage());
        } finally {
            client.close();
        }
    }
}
