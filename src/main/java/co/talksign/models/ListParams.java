package co.talksign.models;

import java.time.Instant;

/** Paging (and, for usage, a time range). All fields optional. */
public final class ListParams {
    private Integer limit;
    private String startingAfter;
    private Instant from;
    private Instant to;

    public static ListParams create() {
        return new ListParams();
    }

    /** Page size. */
    public ListParams limit(int limit) {
        this.limit = limit;
        return this;
    }

    /** Cursor: the last id of the previous page. */
    public ListParams startingAfter(String id) {
        this.startingAfter = id;
        return this;
    }

    /** Usage only: inclusive start. */
    public ListParams from(Instant from) {
        this.from = from;
        return this;
    }

    /** Usage only: exclusive end. */
    public ListParams to(Instant to) {
        this.to = to;
        return this;
    }

    public Integer getLimit() { return limit; }
    public String getStartingAfter() { return startingAfter; }
    public Instant getFrom() { return from; }
    public Instant getTo() { return to; }
}
