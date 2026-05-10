package com.verifip.sdk.models;

import org.json.JSONObject;

/**
 * Response from a WHOIS lookup containing network, organization,
 * and ASN information.
 */
public class WhoisResponse {

    private final String requestId;
    private final String ip;
    private final String networkCidr;
    private final String networkName;
    private final String orgName;
    private final String abuseContact;
    private final String rir;
    private final String allocationDate;
    private final String countryCode;
    private final int asn;
    private final String asnOrg;

    private WhoisResponse(String requestId, String ip, String networkCidr, String networkName,
                          String orgName, String abuseContact, String rir, String allocationDate,
                          String countryCode, int asn, String asnOrg) {
        this.requestId = requestId;
        this.ip = ip;
        this.networkCidr = networkCidr;
        this.networkName = networkName;
        this.orgName = orgName;
        this.abuseContact = abuseContact;
        this.rir = rir;
        this.allocationDate = allocationDate;
        this.countryCode = countryCode;
        this.asn = asn;
        this.asnOrg = asnOrg;
    }

    /**
     * Parse a WhoisResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return a WhoisResponse instance
     */
    public static WhoisResponse fromJson(JSONObject json) {
        return new WhoisResponse(
                json.optString("request_id", ""),
                json.optString("ip", ""),
                json.optString("network_cidr", ""),
                json.optString("network_name", ""),
                json.optString("org_name", ""),
                json.optString("abuse_contact", ""),
                json.optString("rir", ""),
                json.optString("allocation_date", ""),
                json.optString("country_code", ""),
                json.optInt("asn", 0),
                json.optString("asn_org", "")
        );
    }

    public String getRequestId() { return requestId; }
    public String getIp() { return ip; }
    public String getNetworkCidr() { return networkCidr; }
    public String getNetworkName() { return networkName; }
    public String getOrgName() { return orgName; }
    public String getAbuseContact() { return abuseContact; }
    public String getRir() { return rir; }
    public String getAllocationDate() { return allocationDate; }
    public String getCountryCode() { return countryCode; }
    public int getAsn() { return asn; }
    public String getAsnOrg() { return asnOrg; }

    @Override
    public String toString() {
        return String.format("WhoisResponse(ip='%s', networkCidr='%s', orgName='%s', asn=%d)",
                ip, networkCidr, orgName, asn);
    }
}
