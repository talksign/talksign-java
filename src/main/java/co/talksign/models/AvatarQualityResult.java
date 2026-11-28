package co.talksign.models;

import java.util.List;

/** Free avatar quality pre-check. */
public class AvatarQualityResult {
    public boolean ok;
    public List<QualityCheck> checks;
    public List<Message> warnings;
}
