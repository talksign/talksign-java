package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** One available voice. */
public class Voice {
    public String id;
    public String name;
    @JsonProperty("default")
    public boolean isDefault;
}
