package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/** The avatar's rest-pose loop, played between sentences (signed URL). */
public class IdleClip {
    public String url;
    @JsonProperty("expires_at")
    public Instant expiresAt;
}
