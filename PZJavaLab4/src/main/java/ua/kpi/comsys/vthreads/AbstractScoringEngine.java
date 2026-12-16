package ua.kpi.comsys.vthreads;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Спільна логіка: валідація вхідних даних та формування вердикту. */
public abstract class AbstractScoringEngine implements FinancialScoringEngine, AutoCloseable {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("1000.00");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000.00");
    private static final int APPROVAL_SCORE = 650;

    protected final List<Bureau> bureaus;

    protected AbstractScoringEngine(List<Bureau> bureaus) {
        this.bureaus = List.copyOf(bureaus);
    }

    @Override
    public final ScoringVerdict evaluateRequest(CreditRequest request) {
        validate(request);
        long start = System.nanoTime();
        List<RiskScore> scores = collectScores(request);
        boolean blacklisted = scores.stream().anyMatch(RiskScore::isBlacklisted);
        int finalScore = blacklisted
                ? 0
                : scores.stream().mapToInt(RiskScore::score).sum() / scores.size();
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        return new ScoringVerdict(
                "TRACE-FIN-" + UUID.randomUUID(),
                request,
                finalScore,
                !blacklisted && finalScore >= APPROVAL_SCORE,
                elapsedMs);
    }

    /** Паралельно опитує всі агентства. */
    protected abstract List<RiskScore> collectScores(CreditRequest request);

    @Override
    public void close() {
    }

    private static void validate(CreditRequest request) {
        require(request != null, "request must not be null");
        require(request.taxId() != null && request.taxId().matches("\\d{10}"),
                "taxId must contain exactly 10 digits");
        BigDecimal amount = request.requestedAmount();
        require(amount != null && amount.compareTo(MIN_AMOUNT) >= 0 && amount.compareTo(MAX_AMOUNT) <= 0,
                "requestedAmount must be between 1000.00 and 1000000.00");
        require(request.termMonths() >= 1 && request.termMonths() <= 120,
                "termMonths must be between 1 and 120");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
