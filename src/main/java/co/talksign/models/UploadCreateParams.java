package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Asks for a signed upload link (≤ 500 MB). */
public final class UploadCreateParams {
    @JsonProperty("content_type")
    private String contentType;
    @JsonProperty("size_bytes")
    private long sizeBytes;

    /** Creates the params. */
    public static UploadCreateParams of(String contentType, long sizeBytes) {
        UploadCreateParams p = new UploadCreateParams();
        p.contentType = contentType;
        p.sizeBytes = sizeBytes;
        return p;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }
}
