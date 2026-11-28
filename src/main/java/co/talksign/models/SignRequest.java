package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/** Input of the speech-to-sign endpoints. */
public final class SignRequest {
    @JsonProperty("text")
    private String text;
    @JsonProperty("language")
    private String language;
    @JsonProperty("avatar")
    private String avatar;
    @JsonProperty("model")
    private String model;
    @JsonProperty("durationSeconds")
    private Double durationSeconds;
    @JsonProperty("config")
    private Map<String, Object> config;
    @JsonProperty("mode")
    private String mode;

    /** Creates the params. */
    public static SignRequest of(String text) {
        SignRequest p = new SignRequest();
        p.text = text;
        return p;
    }

    /** Sign language: {@code asl} (default) or {@code bsl}. */
    public SignRequest language(String language) {
        this.language = language;
        return this;
    }

    /** Preset ({@code arthur}, {@code amara}) or custom avatar id. */
    public SignRequest avatar(String avatar) {
        this.avatar = avatar;
        return this;
    }

    /** Model id, e.g. {@code echo-2.0}. */
    public SignRequest model(String model) {
        this.model = model;
        return this;
    }

    /** Optional length hint in seconds. */
    public SignRequest durationSeconds(Double durationSeconds) {
        this.durationSeconds = durationSeconds;
        return this;
    }

    /** Extra engine config. */
    public SignRequest config(Map<String, Object> config) {
        this.config = config;
        return this;
    }

    /** Only for {@code speechToSign().create}: {@code realtime} (default), {@code studio} or {@code render}. */
    public SignRequest mode(String mode) {
        this.mode = mode;
        return this;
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

    public Double getDurationSeconds() {
        return durationSeconds;
    }

    public Map<String, Object> getConfig() {
        return config;
    }

    public String getMode() {
        return mode;
    }
}
