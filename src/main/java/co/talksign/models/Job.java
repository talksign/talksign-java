package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;

/** An async task ({@code sign_video}, {@code captions}, {@code sign_morph}). */
public class Job {
    public String id;
    public String object;
    public String type;
    public String status;
    @JsonProperty("created_at")
    public Instant createdAt;
    @JsonProperty("started_at")
    public Instant startedAt;
    @JsonProperty("finished_at")
    public Instant finishedAt;
    public JsonNode result;
    public Message error;
    public JobUsage usage;

    /** True once the job succeeded, failed or was canceled. */
    public boolean isDone() {
        return "succeeded".equals(status) || "failed".equals(status) || "canceled".equals(status);
    }
}
