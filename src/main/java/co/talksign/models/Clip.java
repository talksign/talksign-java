package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

/** One word of a realtime playlist. Play {@code inUrl} (at {@code inOutSpeed}), then {@code url} from
 * {@code activeStartS} to {@code activeEndS}, then {@code outUrl}. When in/out are null, play {@code url} in full. */
public class Clip {
    public String gloss;
    public JsonNode group;
    public String letter;
    public String url;
    public String alphaUrl;
    public String tier;
    public Transition transition;
    @JsonProperty("in_url")
    public String inUrl;
    @JsonProperty("out_url")
    public String outUrl;
    @JsonProperty("in_alpha_url")
    public String inAlphaUrl;
    @JsonProperty("out_alpha_url")
    public String outAlphaUrl;
    @JsonProperty("active_start_s")
    public Double activeStartS;
    @JsonProperty("active_end_s")
    public Double activeEndS;
    @JsonProperty("in_out_speed")
    public Double inOutSpeed;
}
