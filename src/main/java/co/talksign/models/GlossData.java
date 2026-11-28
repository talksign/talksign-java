package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Gloss tokens. */
public class GlossData {
    public String text;
    public String language;
    public String gloss;
    public List<String> glosses;
    @JsonProperty("proper_nouns")
    public List<String> properNouns;
}
