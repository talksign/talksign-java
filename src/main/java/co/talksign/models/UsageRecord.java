package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/** One billed call. */
public class UsageRecord {
    public String id;
    public String object;
    @JsonProperty("created_at")
    public Instant createdAt;
    public String endpoint;
    public int status;
    public String product;
    public Double quantity;
    public String unit;
    @JsonProperty("cost_usd")
    public Double costUsd;
    @JsonProperty("api_key_id")
    public String apiKeyId;
}
