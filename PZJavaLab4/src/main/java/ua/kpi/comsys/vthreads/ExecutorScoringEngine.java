package ua.kpi.comsys.vthreads;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Блокуючі запити, що виконуються на переданому ExecutorService. */
abstract class ExecutorScoringEngine extends AbstractScoringEngine {

    private final ExecutorService executor;

    ExecutorScoringEngine(List<Bureau> bureaus, ExecutorService executor) {
        super(bureaus);
        this.executor = executor;
    }

    @Override
    protected List<RiskScore> collectScores(CreditRequest request) {
        List<Callable<RiskScore>> calls = bureaus.stream()
                .<Callable<RiskScore>>map(bureau -> () -> bureau.fetch(request))
                .toList();
        try {
            List<RiskScore> scores = new ArrayList<>();
            for (Future<RiskScore> future : executor.invokeAll(calls)) {
                scores.add(future.get());
            }
            return scores;
        } catch (ExecutionException e) {
            throw new ScoringException("Bureau call failed", e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ScoringException("Scoring interrupted", e);
        }
    }

    @Override
    public void close() {
        executor.close();
    }
}
