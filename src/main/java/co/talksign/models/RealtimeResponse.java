package co.talksign.models;


/** Answer of {@code POST /v1/speech-to-sign/realtime}. */
public class RealtimeResponse {
    public boolean success;
    public RealtimeData data;
    public Usage usage;
}
