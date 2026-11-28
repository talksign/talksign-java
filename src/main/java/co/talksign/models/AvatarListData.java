package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Preset and custom avatars. */
public class AvatarListData {
    @JsonProperty("system_avatars")
    public List<Avatar> systemAvatars;
    @JsonProperty("custom_avatars")
    public List<Avatar> customAvatars;
    public int total;
}
