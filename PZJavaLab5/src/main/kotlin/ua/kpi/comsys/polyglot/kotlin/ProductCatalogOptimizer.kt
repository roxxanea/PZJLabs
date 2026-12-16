package ua.kpi.comsys.polyglot.kotlin

import java.math.BigDecimal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.future
import ua.kpi.comsys.polyglot.java.JavaProductRepository
import ua.kpi.comsys.polyglot.java.PricingSummary
import ua.kpi.comsys.polyglot.java.ProductBatchQuery

class ProductCatalogOptimizer(
    private val repository: JavaProductRepository,
) : AutoCloseable {

    private val loomDispatcher = Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + loomDispatcher)

    suspend fun calculateBatchValue(
        query: ProductBatchQuery,
        defaultPrice: BigDecimal,
    ): PricingSummary = coroutineScope {
        val prices = query.productIds()
            .map { id ->
                async(loomDispatcher) {
                    // Явний non-null тип: без "?:" код не скомпілюється
                    val price: BigDecimal = repository.findBasePrice(id) ?: defaultPrice
                    price
                }
            }
            .awaitAll()
        val sum = prices.fold(BigDecimal.ZERO, BigDecimal::add)
        PricingSummary(prices.size, sum, listOf(query.categoryFilter()))
    }

    @JvmOverloads
    @Throws(IllegalArgumentException::class)
    fun calculateBatchValueAsync(
        productIds: List<Long>,
        defaultPrice: BigDecimal = BigDecimal.TEN,
    ): CompletableFuture<PricingSummary> {
        require(defaultPrice.signum() >= 0) { "Default price must not be negative" }
        val query = ProductBatchQuery(productIds, "ALL")
        return scope.future { calculateBatchValue(query, defaultPrice) }
    }

    override fun close() {
        loomDispatcher.close()
    }

    companion object {
        /** З Java: ProductCatalogOptimizer.of() або ProductCatalogOptimizer.of(repository). */
        @JvmStatic
        @JvmOverloads
        @JvmName("of")
        fun create(repository: JavaProductRepository = JavaProductRepository()): ProductCatalogOptimizer =
            ProductCatalogOptimizer(repository)
    }
}
