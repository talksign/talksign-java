package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Models of one product. */
public class ModelGroup {
    @JsonProperty("default")
    public String defaultModel;
    public List<ModelOption> options;
}
