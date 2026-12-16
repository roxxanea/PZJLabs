package ua.kpi.comsys.vthreads;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Навантажувальний тест трьох реалізацій.
 * Аргументи (необов'язкові): кількість запитів і кількість запитів розігріву.
 */
public class PerformanceBenchmarkMain {

    private static final CreditRequest REQUEST =
            new CreditRequest("1234567890", new BigDecimal("50000.00"), 24);

    public static void main(String[] args) throws Exception {
        int requests = args.length > 0 ? Integer.parseInt(args[0]) : 10_000;
        int warmup = args.length > 1 ? Integer.parseInt(args[1]) : 1_000;

        List<String> report = new ArrayList<>();
        report.add("# Результати бенчмарку");
        report.add("");
        report.add("Запитів: " + requests + ", розігрів: " + warmup
                + ", ядер: " + Runtime.getRuntime().availableProcessors()
                + ", Java " + Runtime.version().feature());
        report.add("");
        report.add("| Підхід | Час, с | ops/sec | p50, мс | p95, мс | p99, мс | Пік потоків | Пік Heap, МБ |");
        report.add("|---|---|---|---|---|---|---|---|");
        report.forEach(System.out::println);

        run("ThreadPool (10)", ThreadPoolScoringEngine::new, requests, warmup, report);
        run("CompletableFuture", CompletableFutureScoringEngine::new, requests, warmup, report);
        run("Virtual Threads", VirtualThreadScoringEngine::new, requests, warmup, report);

        Files.write(Path.of("benchmark-report.md"), report);
    }

    private static void run(String name, Function<List<Bureau>, AbstractScoringEngine> factory,
                            int requests, int warmup, List<String> report)
            throws InterruptedException, ExecutionException, IOException {
        try (AbstractScoringEngine engine = factory.apply(SimulatedBureau.defaults())) {
            load(engine, warmup);

            System.gc();
            ThreadMXBean threads = ManagementFactory.getThreadMXBean();
            threads.resetPeakThreadCount();

            long[] peakHeap = {usedHeapMb()};
            Thread sampler = Thread.ofPlatform().daemon().start(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    peakHeap[0] = Math.max(peakHeap[0], usedHeapMb());
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            });

            long start = System.nanoTime();
            long[] latencies = load(engine, requests);
            double seconds = (System.nanoTime() - start) / 1e9;

            sampler.interrupt();
            sampler.join();
            Arrays.sort(latencies);

            String row = String.format(Locale.ROOT, "| %s | %.2f | %.0f | %d | %d | %d | %d | %d |",
                    name, seconds, requests / seconds,
                    percentile(latencies, 50), percentile(latencies, 95), percentile(latencies, 99),
                    threads.getPeakThreadCount(), peakHeap[0]);
            report.add(row);
            System.out.println(row);
        }
    }

    /** Надсилає всі запити одночасно й повертає затримку кожного в мс. */
    private static long[] load(FinancialScoringEngine engine, int count)
            throws InterruptedException, ExecutionException {
        long[] latencies = new long[count];
        try (ExecutorService clients = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                int index = i;
                long submitted = System.nanoTime();
                futures.add(clients.submit(() -> {
                    engine.evaluateRequest(REQUEST);
                    latencies[index] = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - submitted);
                }));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        }
        return latencies;
    }

    private static long percentile(long[] sorted, int percent) {
        if (sorted.length == 0) {
            return 0;
        }
        return sorted[(int) Math.ceil(percent / 100.0 * sorted.length) - 1];
    }

    private static long usedHeapMb() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
    }
}
