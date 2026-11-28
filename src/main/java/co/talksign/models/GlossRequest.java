package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Asks for sign-language gloss tokens. */
public final class GlossRequest {
    @JsonProperty("text")
    private String text;
    @JsonProperty("language")
    private String language;

    /** Creates the params. */
    public static GlossRequest of(String text) {
        GlossRequest p = new GlossRequest();
        p.text = text;
        return p;
    }

    /** Sign language. */
    public GlossRequest language(String language) {
        this.language = language;
        return this;
    }

    public String getText() {
        return text;
    }

    public String getLanguage() {
        return language;
    }
}
