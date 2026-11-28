package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/** Creates an async job: {@code sign_video} (text fields) or {@code captions} (videoUploadId + captions). */
public final class JobCreateParams {
    @JsonProperty("type")
    private String type;
    @JsonProperty("text")
    private String text;
    @JsonProperty("language")
    private String language;
    @JsonProperty("avatar")
    private String avatar;
    @JsonProperty("model")
    private String model;
    @JsonProperty("video_upload_id")
    private String videoUploadId;
    @JsonProperty("captions")
    private List<Map<String, Object>> captions;
    @JsonProperty("burn_in")
    private Boolean burnIn;
    @JsonProperty("resolution")
    private String resolution;

    /** Creates the params. */
    public static JobCreateParams of(String type) {
        JobCreateParams p = new JobCreateParams();
        p.type = type;
        return p;
    }

    /** Text to sign ({@code sign_video}). */
    public JobCreateParams text(String text) {
        this.text = text;
        return this;
    }

    /** Language. */
    public JobCreateParams language(String language) {
        this.language = language;
        return this;
    }

    /** Avatar id. */
    public JobCreateParams avatar(String avatar) {
        this.avatar = avatar;
        return this;
    }

    /** Model id. */
    public JobCreateParams model(String model) {
        this.model = model;
        return this;
    }

    /** Upload id from {@code uploads().create} ({@code captions}). */
    public JobCreateParams videoUploadId(String videoUploadId) {
        this.videoUploadId = videoUploadId;
        return this;
    }

    /** Caption lines: {@code start}, {@code end}, {@code text}. */
    public JobCreateParams captions(List<Map<String, Object>> captions) {
        this.captions = captions;
        return this;
    }

    /** Burn captions into the video. */
    public JobCreateParams burnIn(Boolean burnIn) {
        this.burnIn = burnIn;
        return this;
    }

    /** {@code 720p} or {@code 1080p}. */
    public JobCreateParams resolution(String resolution) {
        this.resolution = resolution;
        return this;
    }

    public String getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public String getLanguage() {
        return language;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getModel() {
        return model;
    }

    public String getVideoUploadId() {
        return videoUploadId;
    }

    public List<Map<String, Object>> getCaptions() {
        return captions;
    }

    public Boolean getBurnIn() {
        return burnIn;
    }

    public String getResolution() {
        return resolution;
    }
}
