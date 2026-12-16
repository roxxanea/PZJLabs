package ua.kpi.comsys.vthreads;

import java.util.List;
import java.util.concurrent.Executors;

/** Новий віртуальний потік на кожен блокуючий запит. */
public class VirtualThreadScoringEngine extends ExecutorScoringEngine {

    public VirtualThreadScoringEngine(List<Bureau> bureaus) {
        super(bureaus, Executors.newVirtualThreadPerTaskExecutor());
    }
}
