package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Text to speak. */
public final class VoiceRequest {
    @JsonProperty("text")
    private String text;
    @JsonProperty("voice")
    private String voice;

    /** Creates the params. */
    public static VoiceRequest of(String text) {
        VoiceRequest p = new VoiceRequest();
        p.text = text;
        return p;
    }

    /** Voice id. */
    public VoiceRequest voice(String voice) {
        this.voice = voice;
        return this;
    }

    public String getText() {
        return text;
    }

    public String getVoice() {
        return voice;
    }
}
