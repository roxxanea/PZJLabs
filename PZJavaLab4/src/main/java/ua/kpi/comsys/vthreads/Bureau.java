package ua.kpi.comsys.vthreads;

import java.util.concurrent.CompletableFuture;

public interface Bureau {

    /** Блокуючий запит. */
    RiskScore fetch(CreditRequest request);

    /** Неблокуючий запит. */
    CompletableFuture<RiskScore> fetchAsync(CreditRequest request);
}
