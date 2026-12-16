package ua.kpi.comsys.streams;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

public class SecurityLogAnalyzer {

    private static final String CRITICAL = "CRITICAL";

    /**
     * Повертає першу подію з рівнем CRITICAL. На нескінченному потоці
     * метод завершується, щойно така подія з'явиться.
     */
    public Optional<SecurityLog> findFirstCriticalEvent(Stream<SecurityLog> stream) {
        requireArgument(stream != null, "stream must not be null");
        return stream
                .filter(log -> CRITICAL.equals(log.severityLevel()))
                .findFirst();
    }

    /**
     * Збирає події до першої, час якої дорівнює дедлайну або пізніший.
     * Очікується, що події надходять у хронологічному порядку.
     */
    public List<SecurityLog> getLogsBeforeDeadline(Stream<SecurityLog> stream, LocalDateTime deadline) {
        requireArgument(stream != null, "stream must not be null");
        requireArgument(deadline != null, "deadline must not be null");
        return stream
                .takeWhile(log -> log.timestamp().isBefore(deadline))
                .toList();
    }

    /**
     * Повертає унікальні IP, від яких надійшло щонайменше burstThreshold подій поспіль.
     * Обробка зупиняється, коли знайдено maxIpsToReport адрес.
     */
    public List<String> detectIpBursts(Stream<SecurityLog> stream, int burstThreshold, int maxIpsToReport) {
        requireArgument(stream != null, "stream must not be null");
        requireArgument(burstThreshold > 0, "burstThreshold must be positive");
        requireArgument(maxIpsToReport > 0, "maxIpsToReport must be positive");
        return stream
                .gather(ipBursts(burstThreshold, maxIpsToReport))
                .toList();
    }

    private static Gatherer<SecurityLog, ?, String> ipBursts(int threshold, int maxIps) {
        class State {
            private String currentIp;
            private int seriesLength;
            private final Set<String> reported = new HashSet<>();
        }

        return Gatherer.<SecurityLog, State, String>ofSequential(
                State::new,
                (state, log, downstream) -> {
                    String ip = log.ipAddress();
                    if (ip.equals(state.currentIp)) {
                        state.seriesLength++;
                    } else {
                        state.currentIp = ip;
                        state.seriesLength = 1;
                    }
                    if (state.seriesLength < threshold || !state.reported.add(ip)) {
                        return true;
                    }
                    // false зупиняє читання джерела (short-circuit)
                    return downstream.push(ip) && state.reported.size() < maxIps;
                });
    }

    private static void requireArgument(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
