package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Transition between clips. */
public class Transition {
    public String effect;
    @JsonProperty("duration_ms")
    public Double durationMs;
}
