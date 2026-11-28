package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/** Prepaid credit lot. */
public class CreditLot {
    @JsonProperty("remaining_usd")
    public Double remainingUsd;
    @JsonProperty("expires_at")
    public Instant expiresAt;
}
