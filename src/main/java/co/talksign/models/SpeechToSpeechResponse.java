package co.talksign.models;


/** Answer of {@code POST /v1/speech-to-speech}. */
public class SpeechToSpeechResponse {
    public boolean success;
    public SpeechToSpeechData data;
    public Usage usage;
}
