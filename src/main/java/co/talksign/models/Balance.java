package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** The wallet. */
public class Balance {
    public String object;
    public String currency;
    @JsonProperty("available_usd")
    public Double availableUsd;
    @JsonProperty("reserved_usd")
    public Double reservedUsd;
    @JsonProperty("credit_lots_usd")
    public Double creditLotsUsd;
    public List<CreditLot> lots;
}
