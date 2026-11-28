package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.List;

/** Data of a realtime answer. */
public class RealtimeData {
    public String language;
    public String avatar;
    public String text;
    public List<String> glosses;
    public List<Clip> playlist;
    public IdleClip idle;
    @JsonProperty("expires_at")
    public Instant expiresAt;
    public JsonNode transition;
    @JsonProperty("has_missing")
    public boolean hasMissing;
    public String notice;
    @JsonProperty("requested_avatar")
    public String requestedAvatar;
    public String input;
    public String transcript;
}
