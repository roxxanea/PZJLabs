package ua.kpi.comsys.polyglot.java;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.jspecify.annotations.Nullable;

public class JavaProductRepository {

    private final Map<Long, BigDecimal> prices = Map.of(
            1L, new BigDecimal("199.99"),
            2L, new BigDecimal("49.50"),
            3L, new BigDecimal("1200.00"),
            4L, new BigDecimal("15.25"),
            5L, new BigDecimal("320.00"));

    /** Повертає ціну товару або null, якщо товар невідомий. */
    public @Nullable BigDecimal findBasePrice(long productId) {
        simulateIo();
        return prices.get(productId);
    }

    public String getStoreLocation() {
        return "KPI-COMSYS-MAIN";
    }

    private static void simulateIo() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(150, 251));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Database request interrupted", e);
        }
    }
}
