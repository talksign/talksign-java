package co.talksign;

import co.talksign.errors.TalksignException;
import co.talksign.models.*;
import com.fasterxml.jackson.core.type.TypeReference;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/** Async jobs. */
public final class JobsService {
    private final Transport t;

    JobsService(Transport t) {
        this.t = t;
    }

    /** Queues a job. */
    public Job create(JobCreateParams params) {
        return create(params, RequestOptions.NONE);
    }

    /** Queues a job. */
    public Job create(JobCreateParams params, RequestOptions options) {
        return t.json("POST", "/jobs", null, Transport.Body.json(params), Job.class, options);
    }

    /** One job. */
    public Job get(String id) {
        return get(id, RequestOptions.NONE);
    }

    /** One job. */
    public Job get(String id, RequestOptions options) {
        return t.json("GET", "/jobs/" + Transport.esc(id), null, null, Job.class, options);
    }

    /** Pages through jobs. */
    public Page<Job> list(ListParams params) {
        return list(params, RequestOptions.NONE);
    }

    /** Pages through jobs. */
    public Page<Job> list(ListParams params, RequestOptions options) {
        return t.json("GET", "/jobs", Pages.query(params), null, new TypeReference<Page<Job>>() {}, options);
    }

    /** Cancels a queued or running job. */
    public Job cancel(String id) {
        return cancel(id, RequestOptions.NONE);
    }

    /** Cancels a queued or running job. */
    public Job cancel(String id, RequestOptions options) {
        return t.json("POST", "/jobs/" + Transport.esc(id) + "/cancel", null, null, Job.class, options);
    }

    /**
     * Polls until the job succeeds, fails or is canceled.
     *
     * @throws TalksignException when {@code timeout} passes first
     */
    public Job waitFor(String id, Duration pollInterval, Duration timeout) {
        Instant deadline = Instant.now().plus(timeout);
        while (true) {
            Job job = get(id);
            if (job.isDone()) return job;
            if (Instant.now().plus(pollInterval).isAfter(deadline)) {
                throw new TalksignException("Timed out waiting for job " + id + " (status " + job.status + ").");
            }
            try {
                Thread.sleep(pollInterval.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new TalksignException("Interrupted", e);
            }
        }
    }

    /** Polls every 2 s for up to 30 min. */
    public Job waitFor(String id) {
        return waitFor(id, Duration.ofSeconds(2), Duration.ofMinutes(30));
    }
}
