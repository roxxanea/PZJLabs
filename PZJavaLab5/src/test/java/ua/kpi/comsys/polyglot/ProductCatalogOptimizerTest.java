package ua.kpi.comsys.polyglot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import ua.kpi.comsys.polyglot.java.JavaProductRepository;
import ua.kpi.comsys.polyglot.java.PricingSummary;
import ua.kpi.comsys.polyglot.java.ProductBatchQuery;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.RepositoryExtensionsKt;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Timeout(10)
class ProductCatalogOptimizerTest {

    @Test
    void extensionIsCallableFromJava() {
        assertEquals("<< STORE: KPI-COMSYS-MAIN >>",
                RepositoryExtensionsKt.storeHeader(new JavaProductRepository()));
    }

    @Test
    void repositoryReturnsNullForUnknownProduct() {
        assertNull(new JavaProductRepository().findBasePrice(999));
    }

    @Test
    void usesDefaultPriceForUnknownProduct() {
        try (var service = ProductCatalogOptimizer.of()) {
            PricingSummary summary = service.calculateBatchValueAsync(List.of(1L, 999L)).join();

            assertEquals(2, summary.processedCount());
            assertEquals(new BigDecimal("209.99"), summary.totalCatalogValue());
            assertEquals(List.of("ALL"), summary.categories());
        }
    }

    @Test
    void acceptsCustomDefaultPrice() {
        try (var service = ProductCatalogOptimizer.of(new JavaProductRepository())) {
            var summary = service.calculateBatchValueAsync(List.of(999L), BigDecimal.ONE).join();

            assertEquals(BigDecimal.ONE, summary.totalCatalogValue());
        }
    }

    @Test
    @Timeout(2)
    void readsPricesInParallel() {
        // Послідовно 100 запитів тривали б щонайменше 15 секунд
        try (var service = ProductCatalogOptimizer.of()) {
            var summary = service.calculateBatchValueAsync(Collections.nCopies(100, 2L)).join();

            assertEquals(new BigDecimal("4950.00"), summary.totalCatalogValue());
        }
    }

    @Test
    void handlesEmptyList() {
        try (var service = ProductCatalogOptimizer.of()) {
            var summary = service.calculateBatchValueAsync(List.of()).join();

            assertEquals(0, summary.processedCount());
            assertEquals(BigDecimal.ZERO, summary.totalCatalogValue());
        }
    }

    @Test
    void rejectsNegativeDefaultPrice() {
        try (var service = ProductCatalogOptimizer.of()) {
            assertThrows(IllegalArgumentException.class,
                    () -> service.calculateBatchValueAsync(List.of(1L), BigDecimal.valueOf(-1)));
        }
    }

    @Test
    void queryValidatesAndCopiesInput() {
        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(null, "ALL"));
        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(List.of(), null));

        var ids = new ArrayList<>(List.of(1L));
        var query = new ProductBatchQuery(ids, "ALL");
        ids.add(2L);

        assertEquals(List.of(1L), query.productIds());
    }
}
