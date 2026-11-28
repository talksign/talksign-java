package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/** One stitched MP4. */
public class StudioData {
    @JsonProperty("video_url")
    public String videoUrl;
    @JsonProperty("download_url")
    public String downloadUrl;
    @JsonProperty("expires_at")
    public Instant expiresAt;
    public String requestId;
    public Double durationSeconds;
    public String avatar;
    public String language;
    public String notice;
    @JsonProperty("requested_avatar")
    public String requestedAvatar;
}
