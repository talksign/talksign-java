package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

/** A preset or custom signer. */
public class Avatar {
    public String id;
    public String name;
    @JsonProperty("is_preset")
    public boolean isPreset;
    public List<String> languages;
    public String status;
    @JsonProperty("quality_reasons")
    public List<Message> qualityReasons;
    public String moderationStatus;
    public Double progress;
    @JsonProperty("progress_label")
    public String progressLabel;
    @JsonProperty("estimated_ready_at")
    public Instant estimatedReadyAt;
    @JsonProperty("preview_url")
    public String previewUrl;
    public boolean paused;
    @JsonProperty("preparing_languages")
    public List<String> preparingLanguages;
    public IdleClip idle;
}
