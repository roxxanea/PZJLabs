package ua.kpi.comsys.vthreads;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Асинхронна модель: неблокуючі запити, об'єднані через allOf. */
public class CompletableFutureScoringEngine extends AbstractScoringEngine {

    public CompletableFutureScoringEngine(List<Bureau> bureaus) {
        super(bureaus);
    }

    @Override
    protected List<RiskScore> collectScores(CreditRequest request) {
        List<CompletableFuture<RiskScore>> futures = bureaus.stream()
                .map(bureau -> bureau.fetchAsync(request))
                .toList();
        try {
            return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                    .thenApply(done -> futures.stream().map(CompletableFuture::join).toList())
                    .join();
        } catch (CompletionException e) {
            throw new ScoringException("Bureau call failed", e.getCause());
        }
    }
}
