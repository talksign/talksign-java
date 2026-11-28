package co.talksign;

import co.talksign.models.ListParams;
import java.util.Map;

final class Pages {
    private Pages() {}

    static Map<String, String> query(ListParams p) {
        Map<String, String> q = Transport.query();
        if (p == null) return q;
        if (p.getLimit() != null) q.put("limit", String.valueOf(p.getLimit()));
        if (p.getStartingAfter() != null) q.put("starting_after", p.getStartingAfter());
        if (p.getFrom() != null) q.put("from", p.getFrom().toString());
        if (p.getTo() != null) q.put("to", p.getTo().toString());
        return q;
    }
}
