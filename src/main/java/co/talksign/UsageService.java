package co.talksign;

import co.talksign.models.ListParams;
import co.talksign.models.Page;
import co.talksign.models.UsageRecord;
import com.fasterxml.jackson.core.type.TypeReference;

/** Billed calls. */
public final class UsageService {
    private final Transport t;

    UsageService(Transport t) {
        this.t = t;
    }

    /** Pages through usage records ({@code from} / {@code to} filter by time). */
    public Page<UsageRecord> list(ListParams params) {
        return list(params, RequestOptions.NONE);
    }

    /** Pages through usage records ({@code from} / {@code to} filter by time). */
    public Page<UsageRecord> list(ListParams params, RequestOptions options) {
        return t.json("GET", "/usage", Pages.query(params), null, new TypeReference<Page<UsageRecord>>() {}, options);
    }
}
