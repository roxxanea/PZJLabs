package ua.kpi.comsys.streams;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class SecurityLogAnalyzerTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 1, 1, 0, 0);

    private final SecurityLogAnalyzer analyzer = new SecurityLogAnalyzer();

    private static SecurityLog log(String ip, String level, int second) {
        return new SecurityLog(ip, level, "event " + second, START.plusSeconds(second));
    }

    /** Нескінченний потік: IP повторюються по колу із заданого шаблону. */
    private static Stream<SecurityLog> endless(String... ips) {
        return Stream.iterate(0, i -> i + 1)
                .map(i -> log(ips[i % ips.length], "INFO", i));
    }

    @Test
    void findsFirstCriticalEventInInfiniteStream() {
        Stream<SecurityLog> logs = Stream.iterate(0, i -> i + 1)
                .map(i -> log("10.0.0.1", i >= 5 ? "CRITICAL" : "INFO", i));

        Optional<String> description = analyzer.findFirstCriticalEvent(logs)
                .map(SecurityLog::eventDescription);

        assertEquals(Optional.of("event 5"), description);
    }

    @Test
    void returnsEmptyWhenNoCriticalEvent() {
        Stream<SecurityLog> logs = endless("10.0.0.1").limit(100);

        assertEquals(Optional.empty(), analyzer.findFirstCriticalEvent(logs));
    }

    @Test
    void takesLogsStrictlyBeforeDeadline() {
        List<SecurityLog> result = analyzer.getLogsBeforeDeadline(endless("10.0.0.1"), START.plusSeconds(3));

        assertEquals(3, result.size());
        assertEquals(START.plusSeconds(2), result.getLast().timestamp());
    }

    @Test
    void returnsEmptyListWhenDeadlineAlreadyPassed() {
        assertEquals(List.of(), analyzer.getLogsBeforeDeadline(endless("10.0.0.1"), START));
    }

    @Test
    void stopsInfiniteStreamAfterEnoughBursts() {
        Stream<SecurityLog> logs = endless("A", "A", "A", "B", "C", "C", "C");

        assertEquals(List.of("A", "C"), analyzer.detectIpBursts(logs, 3, 2));
    }

    @Test
    void interruptedSeriesIsNotABurst() {
        Stream<SecurityLog> logs = endless("A", "A", "B").limit(30);

        assertEquals(List.of(), analyzer.detectIpBursts(logs, 3, 1));
    }

    @Test
    void reportsEachIpOnlyOnce() {
        Stream<SecurityLog> logs = endless("A", "A", "B").limit(30);

        assertEquals(List.of("A"), analyzer.detectIpBursts(logs, 2, 5));
    }

    @Test
    void thresholdOfOneReportsDistinctIps() {
        assertEquals(List.of("A", "B"), analyzer.detectIpBursts(endless("A", "B"), 1, 2));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.findFirstCriticalEvent(null));
        assertThrows(IllegalArgumentException.class, () -> analyzer.getLogsBeforeDeadline(null, START));
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.getLogsBeforeDeadline(Stream.empty(), null));
        assertThrows(IllegalArgumentException.class, () -> analyzer.detectIpBursts(null, 1, 1));
    }

    @Test
    void rejectsNonPositiveLimits() {
        assertThrows(IllegalArgumentException.class, () -> analyzer.detectIpBursts(Stream.empty(), 0, 1));
        assertThrows(IllegalArgumentException.class, () -> analyzer.detectIpBursts(Stream.empty(), 1, 0));
    }
}
