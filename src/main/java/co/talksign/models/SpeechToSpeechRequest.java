package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Translates text between spoken languages. */
public final class SpeechToSpeechRequest {
    @JsonProperty("text")
    private String text;
    @JsonProperty("toLang")
    private String toLang;
    @JsonProperty("fromLang")
    private String fromLang;
    @JsonProperty("model")
    private String model;
    @JsonProperty("durationSeconds")
    private Double durationSeconds;

    /** Creates the params. */
    public static SpeechToSpeechRequest of(String text, String toLang) {
        SpeechToSpeechRequest p = new SpeechToSpeechRequest();
        p.text = text;
        p.toLang = toLang;
        return p;
    }

    /** Source language (auto when absent). */
    public SpeechToSpeechRequest fromLang(String fromLang) {
        this.fromLang = fromLang;
        return this;
    }

    /** Model id. */
    public SpeechToSpeechRequest model(String model) {
        this.model = model;
        return this;
    }

    /** Length hint. */
    public SpeechToSpeechRequest durationSeconds(Double durationSeconds) {
        this.durationSeconds = durationSeconds;
        return this;
    }

    public String getText() {
        return text;
    }

    public String getToLang() {
        return toLang;
    }

    public String getFromLang() {
        return fromLang;
    }

    public String getModel() {
        return model;
    }

    public Double getDurationSeconds() {
        return durationSeconds;
    }
}
