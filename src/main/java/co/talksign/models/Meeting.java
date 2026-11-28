package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

/** A Talksign signer bot in Meet / Zoom / Teams. */
public class Meeting {
    public String id;
    public String object;
    public String status;
    public String platform;
    @JsonProperty("meeting_url")
    public String meetingUrl;
    public String avatar;
    public String background;
    @JsonProperty("created_at")
    public Instant createdAt;
    @JsonProperty("joined_at")
    public Instant joinedAt;
    @JsonProperty("ended_at")
    public Instant endedAt;
    @JsonProperty("end_reason")
    public String endReason;
    public boolean paused;
    @JsonProperty("billed_seconds")
    public Double billedSeconds;
    @JsonProperty("cost_usd")
    public Double costUsd;
    @JsonProperty("reserved_usd")
    public Double reservedUsd;
}
