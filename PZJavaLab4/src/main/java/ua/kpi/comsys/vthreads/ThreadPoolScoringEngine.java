package ua.kpi.comsys.vthreads;

import java.util.List;
import java.util.concurrent.Executors;

/** Класична модель: фіксований пул платформних потоків. */
public class ThreadPoolScoringEngine extends ExecutorScoringEngine {

    public static final int POOL_SIZE = 10;

    public ThreadPoolScoringEngine(List<Bureau> bureaus) {
        super(bureaus, Executors.newFixedThreadPool(POOL_SIZE));
    }
}
