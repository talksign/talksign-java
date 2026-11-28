package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Base64 speech. */
public class VoiceAudio {
    @JsonProperty("audio_base64")
    public String audioBase64;
    @JsonProperty("content_type")
    public String contentType;
    public int characters;
}
