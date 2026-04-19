package com.verifip.sdk.models;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Response from a batch IP check containing a list of individual check results.
 */
public class BatchResponse {

    private final List<CheckResponse> results;

    public BatchResponse(List<CheckResponse> results) {
        this.results = results != null
                ? Collections.unmodifiableList(new ArrayList<>(results))
                : Collections.emptyList();
    }

    /**
     * Parse a BatchResponse from a JSON object.
     *
     * @param json the JSON response from the API
     * @return a BatchResponse instance
     */
    public static BatchResponse fromJson(JSONObject json) {
        JSONArray arr = json.optJSONArray("results");
        if (arr == null) {
            return new BatchResponse(Collections.emptyList());
        }

        List<CheckResponse> results = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            results.add(CheckResponse.fromJson(arr.getJSONObject(i)));
        }
        return new BatchResponse(results);
    }

    /**
     * List of individual IP check results.
     */
    public List<CheckResponse> getResults() {
        return results;
    }

    /**
     * Number of results in this batch.
     */
    public int size() {
        return results.size();
    }

    @Override
    public String toString() {
        return String.format("BatchResponse(results=%d)", results.size());
    }
}
