package co.talksign;

import co.talksign.models.Upload;
import co.talksign.models.UploadCreateParams;

/** Signed upload links for source videos. */
public final class UploadsService {
    private final Transport t;

    UploadsService(Transport t) {
        this.t = t;
    }

    /** Signed PUT link (≤ 500 MB); pass its id as {@code videoUploadId} to {@code jobs().create}. */
    public Upload create(UploadCreateParams params) {
        return create(params, RequestOptions.NONE);
    }

    /** Signed PUT link (≤ 500 MB); pass its id as {@code videoUploadId} to {@code jobs().create}. */
    public Upload create(UploadCreateParams params, RequestOptions options) {
        return t.json("POST", "/uploads", null, Transport.Body.json(params), Upload.class, options);
    }
}
