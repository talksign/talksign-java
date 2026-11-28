package co.talksign;

import co.talksign.models.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.LinkedHashMap;
import java.util.Map;

/** Preset and custom avatars. */
public final class AvatarsService {
    private final Transport t;

    AvatarsService(Transport t) {
        this.t = t;
    }

    /** Preset and custom avatars. */
    public AvatarList list() {
        return list(RequestOptions.NONE);
    }

    /** Preset and custom avatars. */
    public AvatarList list(RequestOptions options) {
        return t.json("GET", "/avatars", null, null, AvatarList.class, options);
    }

    /** One avatar (with its {@code idle} loop when available). */
    public AvatarResponse get(String id) {
        return get(id, RequestOptions.NONE);
    }

    /** One avatar (with its {@code idle} loop when available). */
    public AvatarResponse get(String id, RequestOptions options) {
        return t.json("GET", "/avatars/" + Transport.esc(id), null, null, AvatarResponse.class, options);
    }

    /** Uploads a custom avatar photo / video (adds a paid yearly slot; see the docs). {@code strict} treats quality warnings as errors. */
    public AvatarResponse create(FilePart file, String name, boolean strict) {
        return create(file, name, strict, RequestOptions.NONE);
    }

    /** Uploads a custom avatar photo / video (adds a paid yearly slot; see the docs). {@code strict} treats quality warnings as errors. */
    public AvatarResponse create(FilePart file, String name, boolean strict, RequestOptions options) {
        Map<String, String> f = new LinkedHashMap<>();
        f.put("name", name);
        if (strict) f.put("strict", "true");
        return t.json("POST", "/avatars", null, Transport.Body.multipart("file", file, f), AvatarResponse.class, options);
    }

    /** Free quality pre-check; nothing is stored. */
    public AvatarQualityResult validate(FilePart file) {
        return validate(file, RequestOptions.NONE);
    }

    /** Free quality pre-check; nothing is stored. */
    public AvatarQualityResult validate(FilePart file, RequestOptions options) {
        return t.json("POST", "/avatars/validate", null, Transport.Body.multipart("file", file, new LinkedHashMap<>()), AvatarQualityResult.class, options);
    }

    /** Deletes a custom avatar. */
    public JsonNode delete(String id) {
        return delete(id, RequestOptions.NONE);
    }

    /** Deletes a custom avatar. */
    public JsonNode delete(String id, RequestOptions options) {
        return t.json("DELETE", "/avatars/" + Transport.esc(id), null, null, JsonNode.class, options);
    }
}
