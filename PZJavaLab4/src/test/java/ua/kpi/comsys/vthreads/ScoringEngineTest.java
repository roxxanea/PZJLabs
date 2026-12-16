package ua.kpi.comsys.vthreads;

import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(10)
class ScoringEngineTest {

    private static final CreditRequest VALID = request("1234567890", "5000.00", 12);

    static Stream<Function<List<Bureau>, AbstractScoringEngine>> engines() {
        return Stream.of(
                ThreadPoolScoringEngine::new,
                CompletableFutureScoringEngine::new,
                VirtualThreadScoringEngine::new);
    }

    private static CreditRequest request(String taxId, String amount, int months) {
        return new CreditRequest(taxId, new BigDecimal(amount), months);
    }

    /** Агентство з наперед заданою відповіддю. */
    private static Bureau bureau(int score, boolean blacklisted, int delayMs) {
        RiskScore result = new RiskScore("test", score, blacklisted);
        return new Bureau() {
            @Override
            public RiskScore fetch(CreditRequest request) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    throw new IllegalStateException(e);
                }
                return result;
            }

            @Override
            public CompletableFuture<RiskScore> fetchAsync(CreditRequest request) {
                return CompletableFuture.supplyAsync(() -> result,
                        CompletableFuture.delayedExecutor(delayMs, TimeUnit.MILLISECONDS));
            }
        };
    }

    private static Bureau failing() {
        return new Bureau() {
            @Override
            public RiskScore fetch(CreditRequest request) {
                throw new IllegalStateException("timeout");
            }

            @Override
            public CompletableFuture<RiskScore> fetchAsync(CreditRequest request) {
                return CompletableFuture.failedFuture(new IllegalStateException("timeout"));
            }
        };
    }

    @ParameterizedTest
    @MethodSource("engines")
    void approvesAverageOfAtLeast650(Function<List<Bureau>, AbstractScoringEngine> factory) {
        try (var engine = factory.apply(List.of(
                bureau(600, false, 0), bureau(650, false, 0), bureau(700, false, 0)))) {
            ScoringVerdict verdict = engine.evaluateRequest(VALID);

            assertEquals(650, verdict.finalScore());
            assertTrue(verdict.approved());
            assertTrue(verdict.traceId().startsWith("TRACE-FIN-"));
        }
    }

    @ParameterizedTest
    @MethodSource("engines")
    void rejectsAverageBelow650(Function<List<Bureau>, AbstractScoringEngine> factory) {
        try (var engine = factory.apply(List.of(
                bureau(649, false, 0), bureau(649, false, 0), bureau(649, false, 0)))) {
            assertFalse(engine.evaluateRequest(VALID).approved());
        }
    }

    @ParameterizedTest
    @MethodSource("engines")
    void blacklistResetsScore(Function<List<Bureau>, AbstractScoringEngine> factory) {
        try (var engine = factory.apply(List.of(
                bureau(850, false, 0), bureau(850, false, 0), bureau(850, true, 0)))) {
            ScoringVerdict verdict = engine.evaluateRequest(VALID);

            assertEquals(0, verdict.finalScore());
            assertFalse(verdict.approved());
        }
    }

    @ParameterizedTest
    @MethodSource("engines")
    void wrapsBureauFailure(Function<List<Bureau>, AbstractScoringEngine> factory) {
        try (var engine = factory.apply(List.of(bureau(700, false, 0), failing(), bureau(700, false, 0)))) {
            assertThrows(ScoringException.class, () -> engine.evaluateRequest(VALID));
        }
    }

    @ParameterizedTest
    @MethodSource("engines")
    void queriesBureausInParallel(Function<List<Bureau>, AbstractScoringEngine> factory) {
        Bureau slow = bureau(700, false, 300);
        try (var engine = factory.apply(List.of(slow, slow, slow))) {
            assertTrue(engine.evaluateRequest(VALID).processingTimeMs() < 800);
        }
    }

    @ParameterizedTest
    @MethodSource("engines")
    void rejectsInvalidInput(Function<List<Bureau>, AbstractScoringEngine> factory) {
        List<CreditRequest> invalid = List.of(
                request("123", "5000", 12),
                request("12345abcde", "5000", 12),
                request("1234567890", "999.99", 12),
                request("1234567890", "1000000.01", 12),
                request("1234567890", "5000", 0),
                request("1234567890", "5000", 121),
                new CreditRequest(null, BigDecimal.valueOf(5000), 12),
                new CreditRequest("1234567890", null, 12));
        try (var engine = factory.apply(List.of(bureau(700, false, 0)))) {
            invalid.forEach(r -> assertThrows(IllegalArgumentException.class, () -> engine.evaluateRequest(r)));
            assertThrows(IllegalArgumentException.class, () -> engine.evaluateRequest(null));
        }
    }

    @ParameterizedTest
    @MethodSource("engines")
    void acceptsBoundaryValues(Function<List<Bureau>, AbstractScoringEngine> factory) {
        try (var engine = factory.apply(List.of(bureau(700, false, 0)))) {
            assertDoesNotThrow(() -> engine.evaluateRequest(request("0000000000", "1000.00", 1)));
            assertDoesNotThrow(() -> engine.evaluateRequest(request("9999999999", "1000000.00", 120)));
        }
    }
}
