package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Sends a signer bot to a meeting. The disclosure must be accepted. */
public final class MeetingCreateParams {
    @JsonProperty("meeting_url")
    private String meetingUrl;
    @JsonProperty("disclosure_accepted")
    private boolean disclosureAccepted = true;
    @JsonProperty("avatar")
    private String avatar;
    @JsonProperty("background")
    private String background;

    /** Creates the params. */
    public static MeetingCreateParams of(String meetingUrl) {
        MeetingCreateParams p = new MeetingCreateParams();
        p.meetingUrl = meetingUrl;
        return p;
    }

    /** {@code arthur} or {@code amara}. */
    public MeetingCreateParams avatar(String avatar) {
        this.avatar = avatar;
        return this;
    }

    /** Background colour or image. */
    public MeetingCreateParams background(String background) {
        this.background = background;
        return this;
    }

    public String getMeetingUrl() {
        return meetingUrl;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getBackground() {
        return background;
    }
}
