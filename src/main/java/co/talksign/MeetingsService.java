package co.talksign;

import co.talksign.models.Meeting;
import co.talksign.models.MeetingCreateParams;

/** A Talksign signer bot in Meet / Zoom / Teams. */
public final class MeetingsService {
    private final Transport t;

    MeetingsService(Transport t) {
        this.t = t;
    }

    /** Sends the bot to a meeting. */
    public Meeting create(MeetingCreateParams params) {
        return create(params, RequestOptions.NONE);
    }

    /** Sends the bot to a meeting. */
    public Meeting create(MeetingCreateParams params, RequestOptions options) {
        return t.json("POST", "/meetings", null, Transport.Body.json(params), Meeting.class, options);
    }

    /** One meeting. */
    public Meeting get(String id) {
        return get(id, RequestOptions.NONE);
    }

    /** One meeting. */
    public Meeting get(String id, RequestOptions options) {
        return t.json("GET", "/meetings/" + Transport.esc(id), null, null, Meeting.class, options);
    }

    /** Makes the bot leave. */
    public Meeting stop(String id) {
        return stop(id, RequestOptions.NONE);
    }

    /** Makes the bot leave. */
    public Meeting stop(String id, RequestOptions options) {
        return t.json("POST", "/meetings/" + Transport.esc(id) + "/stop", null, null, Meeting.class, options);
    }
}
