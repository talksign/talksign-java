package co.talksign.models;

import com.fasterxml.jackson.databind.JsonNode;

/** Answer of {@code POST /v1/speech-to-sign}: realtime or studio data depending on the mode
 * (read {@code data} with {@code Talksign.json().treeToValue(data, RealtimeData.class)}). */
public class CreateSignResponse {
    public boolean success;
    public JsonNode data;
    public Usage usage;
}
