package co.talksign;

import co.talksign.models.ModelsResponse;
import co.talksign.models.WarmupResponse;

/** Models and engine warm-up. */
public final class ModelsService {
    private final Transport t;

    ModelsService(Transport t) {
        this.t = t;
    }

    /** Models per product. */
    public ModelsResponse list() {
        return list(RequestOptions.NONE);
    }

    /** Models per product. */
    public ModelsResponse list(RequestOptions options) {
        return t.json("GET", "/models", null, null, ModelsResponse.class, options);
    }

    /** Wakes the signing engine (free, 6/min per key). */
    public WarmupResponse warmup() {
        return warmup(RequestOptions.NONE);
    }

    /** Wakes the signing engine (free, 6/min per key). */
    public WarmupResponse warmup(RequestOptions options) {
        return t.json("POST", "/warmup", null, null, WarmupResponse.class, options);
    }
}
