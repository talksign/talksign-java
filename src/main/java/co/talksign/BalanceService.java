package co.talksign;

import co.talksign.models.Balance;

/** The wallet. */
public final class BalanceService {
    private final Transport t;

    BalanceService(Transport t) {
        this.t = t;
    }

    /** Wallet balance. */
    public Balance retrieve() {
        return retrieve(RequestOptions.NONE);
    }

    /** Wallet balance. */
    public Balance retrieve(RequestOptions options) {
        return t.json("GET", "/balance", null, null, Balance.class, options);
    }
}
