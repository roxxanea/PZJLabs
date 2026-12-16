package ua.kpi.comsys.vthreads;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/** Імітація агентства із затримкою мережі. */
public class SimulatedBureau implements Bureau {

    private final String name;
    private final int minDelayMs;
    private final int maxDelayMs;
    private final double blacklistProbability;

    public SimulatedBureau(String name, int minDelayMs, int maxDelayMs, double blacklistProbability) {
        this.name = name;
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.blacklistProbability = blacklistProbability;
    }

    /** Три агентства з умови: затримка 300-700 мс. */
    public static List<Bureau> defaults() {
        return List.of(
                new SimulatedBureau("CreditHistory", 300, 700, 0),
                new SimulatedBureau("BankInternalScoring", 300, 700, 0),
                new SimulatedBureau("BlacklistRegistry", 300, 700, 0.05));
    }

    @Override
    public RiskScore fetch(CreditRequest request) {
        try {
            Thread.sleep(randomDelay());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while calling " + name, e);
        }
        return randomScore();
    }

    @Override
    public CompletableFuture<RiskScore> fetchAsync(CreditRequest request) {
        // Затримка планується таймером і не займає жодного потоку
        return CompletableFuture.supplyAsync(
                this::randomScore,
                CompletableFuture.delayedExecutor(randomDelay(), TimeUnit.MILLISECONDS));
    }

    private int randomDelay() {
        return ThreadLocalRandom.current().nextInt(minDelayMs, maxDelayMs + 1);
    }

    private RiskScore randomScore() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return new RiskScore(name, random.nextInt(300, 851), random.nextDouble() < blacklistProbability);
    }
}
