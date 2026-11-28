package co.talksign.models;


/** Answer of {@code POST /v1/speech-to-sign/gloss}. */
public class GlossResponse {
    public boolean success;
    public GlossData data;
    public Usage usage;
}
