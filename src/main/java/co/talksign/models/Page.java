package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** A page of results. */
public class Page<T> {
    public String object;
    public List<T> data;
    @JsonProperty("has_more")
    public boolean hasMore;
}
