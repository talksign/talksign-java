package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Map;

/** A signed PUT link for a source video. */
public class Upload {
    public String id;
    public String object;
    @JsonProperty("upload_url")
    public String uploadUrl;
    public String method;
    public Map<String, String> headers;
    @JsonProperty("expires_at")
    public Instant expiresAt;
}
