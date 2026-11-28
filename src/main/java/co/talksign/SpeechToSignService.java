package co.talksign;

import co.talksign.models.*;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/** Text / speech to sign-language video (Echo 2.0). */
public final class SpeechToSignService {
    private final Transport t;

    SpeechToSignService(Transport t) {
        this.t = t;
    }

    /** Playlist of short signed clip URLs for the text (plus the avatar's idle loop). */
    public RealtimeResponse realtime(SignRequest params) {
        return realtime(params, RequestOptions.NONE);
    }

    /** Playlist of short signed clip URLs for the text (plus the avatar's idle loop). */
    public RealtimeResponse realtime(SignRequest params, RequestOptions options) {
        return t.json("POST", "/speech-to-sign/realtime", null, Transport.Body.json(params), RealtimeResponse.class, options);
    }

    /** Signs speech: the audio is transcribed, then signed (billed on audio length). Null strings are omitted. */
    public RealtimeResponse realtimeAudio(FilePart audio, String spokenLanguage, String language, String avatar) {
        return realtimeAudio(audio, spokenLanguage, language, avatar, RequestOptions.NONE);
    }

    /** Signs speech: the audio is transcribed, then signed (billed on audio length). Null strings are omitted. */
    public RealtimeResponse realtimeAudio(FilePart audio, String spokenLanguage, String language, String avatar, RequestOptions options) {
        Map<String, String> f = new LinkedHashMap<>();
        f.put("spokenLanguage", spokenLanguage);
        f.put("language", language);
        f.put("avatar", avatar);
        return t.json("POST", "/speech-to-sign/realtime", null, Transport.Body.multipart("audio", audio, f), RealtimeResponse.class, options);
    }

    /** Auto route: realtime by default, studio when {@code mode} is {@code studio} / {@code render}. */
    public CreateSignResponse create(SignRequest params) {
        return create(params, RequestOptions.NONE);
    }

    /** Auto route: realtime by default, studio when {@code mode} is {@code studio} / {@code render}. */
    public CreateSignResponse create(SignRequest params, RequestOptions options) {
        return t.json("POST", "/speech-to-sign", null, Transport.Body.json(params), CreateSignResponse.class, options);
    }

    /** Renders one stitched MP4 and waits for it. */
    public StudioResponse studio(SignRequest params) {
        return studio(params, RequestOptions.NONE);
    }

    /** Renders one stitched MP4 and waits for it. */
    public StudioResponse studio(SignRequest params, RequestOptions options) {
        return t.json("POST", "/speech-to-sign/studio", null, Transport.Body.json(params), StudioResponse.class, options);
    }

    /** Queues the studio render as a job (poll with {@code jobs().waitFor}). */
    public Job studioAsync(SignRequest params) {
        return studioAsync(params, RequestOptions.NONE);
    }

    /** Queues the studio render as a job (poll with {@code jobs().waitFor}). */
    public Job studioAsync(SignRequest params, RequestOptions options) {
        Map<String, String> q = Transport.query();
        q.put("async", "true");
        return t.json("POST", "/speech-to-sign/studio", q, Transport.Body.json(params), Job.class, options);
    }

    /** Sign-language gloss tokens for the text. */
    public GlossResponse gloss(GlossRequest params) {
        return gloss(params, RequestOptions.NONE);
    }

    /** Sign-language gloss tokens for the text. */
    public GlossResponse gloss(GlossRequest params, RequestOptions options) {
        return t.json("POST", "/speech-to-sign/gloss", null, Transport.Body.json(params), GlossResponse.class, options);
    }

    /** Downloads a studio-rendered MP4 (close the stream). Add a {@code Range} header via options for partial content. */
    public InputStream video(String requestId) {
        return video(requestId, RequestOptions.NONE);
    }

    /** Downloads a studio-rendered MP4 (close the stream). Add a {@code Range} header via options for partial content. */
    public InputStream video(String requestId, RequestOptions options) {
        return t.stream("GET", "/speech-to-sign/video/" + Transport.esc(requestId), "video/mp4", options);
    }
}
