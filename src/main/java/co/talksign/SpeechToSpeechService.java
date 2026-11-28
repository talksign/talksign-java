package co.talksign;

import co.talksign.models.SpeechToSpeechRequest;
import co.talksign.models.SpeechToSpeechResponse;

/** Translation between spoken languages. */
public final class SpeechToSpeechService {
    private final Transport t;

    SpeechToSpeechService(Transport t) {
        this.t = t;
    }

    /** Translates the text. */
    public SpeechToSpeechResponse create(SpeechToSpeechRequest params) {
        return create(params, RequestOptions.NONE);
    }

    /** Translates the text. */
    public SpeechToSpeechResponse create(SpeechToSpeechRequest params, RequestOptions options) {
        return t.json("POST", "/speech-to-speech", null, Transport.Body.json(params), SpeechToSpeechResponse.class, options);
    }
}
