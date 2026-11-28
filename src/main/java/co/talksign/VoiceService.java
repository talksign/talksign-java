package co.talksign;

import co.talksign.models.*;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.LinkedHashMap;
import java.util.Map;

/** Text to speech. */
public final class VoiceService {
    private final Transport t;

    VoiceService(Transport t) {
        this.t = t;
    }

    /** MP3 audio bytes. */
    public byte[] create(VoiceRequest params) {
        return create(params, RequestOptions.NONE);
    }

    /** MP3 audio bytes. */
    public byte[] create(VoiceRequest params, RequestOptions options) {
        return t.bytes("POST", "/voice", Transport.Body.json(withFormat(params, "mp3")), "audio/mpeg", options);
    }

    /** Base64 audio plus usage. */
    public VoiceJsonResponse createJson(VoiceRequest params) {
        return createJson(params, RequestOptions.NONE);
    }

    /** Base64 audio plus usage. */
    public VoiceJsonResponse createJson(VoiceRequest params, RequestOptions options) {
        return t.json("POST", "/voice", null, Transport.Body.json(withFormat(params, "json")), VoiceJsonResponse.class, options);
    }

    /** Available voices. */
    public Page<Voice> voices() {
        return voices(RequestOptions.NONE);
    }

    /** Available voices. */
    public Page<Voice> voices(RequestOptions options) {
        return t.json("GET", "/voice/voices", null, null, new TypeReference<Page<Voice>>() {}, options);
    }

    private static Map<String, Object> withFormat(VoiceRequest p, String format) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("text", p.getText());
        if (p.getVoice() != null) m.put("voice", p.getVoice());
        m.put("response_format", format);
        return m;
    }
}
