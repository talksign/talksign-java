package co.talksign.models;


/** Answer of {@code POST /v1/speech-to-sign/studio}. */
public class StudioResponse {
    public boolean success;
    public StudioData data;
    public Usage usage;
}
