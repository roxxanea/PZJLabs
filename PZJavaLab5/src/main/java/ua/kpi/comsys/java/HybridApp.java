package ua.kpi.comsys.java;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import ua.kpi.comsys.polyglot.java.JavaProductRepository;
import ua.kpi.comsys.polyglot.java.PricingSummary;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.RepositoryExtensionsKt;

public class HybridApp {

    public static void main(String[] args) {
        System.out.println("=== Java 25 - Kotlin Polyglot Interop Application ===");

        var repo = new JavaProductRepository();

        String badge = RepositoryExtensionsKt.storeHeader(repo);
        System.out.println("Extension Result: " + badge);

        try (var service = ProductCatalogOptimizer.of(repo)) {
            List<Long> ids = List.of(1L, 2L, 3L, 999L);

            CompletableFuture<PricingSummary> future = service.calculateBatchValueAsync(ids);
            System.out.println("Processed result (default price 10): " + future.join());

            PricingSummary custom = service.calculateBatchValueAsync(ids, BigDecimal.ONE).join();
            System.out.println("Processed result (default price 1): " + custom);

            try {
                service.calculateBatchValueAsync(ids, BigDecimal.valueOf(-1));
            } catch (IllegalArgumentException e) {
                System.out.println("Validation: " + e.getMessage());
            }
        }
    }
}
