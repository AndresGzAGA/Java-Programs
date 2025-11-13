import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class TransactionAnomalyDetectorTest {

    private TransactionAnomalyDetector detector;

    @BeforeEach
    void setUp() {
        detector = new TransactionAnomalyDetector();
    }

    // ---------- Tests for countAnomalies(List<Integer>) ----------

    @Test
    void testEmptyTransferListHasZeroAnomalies() {
        int anomalies = detector.countAnomalies(Collections.emptyList());
        assertEquals(0, anomalies,
                "Empty transfer list should yield 0 anomalies.");
    }

    @Test
    void testSingleTransferCannotBeAnomalous() {
        int anomalies = detector.countAnomalies(Collections.singletonList(42));
        assertEquals(0, anomalies,
                "A single transfer cannot form a sum of two or more preceding transfers.");
    }

    @Test
    void testTwoTransfersNoAnomalies() {
        List<Integer> transfers = Arrays.asList(100, 200);
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(0, anomalies,
                "With only two transfers, no entry has two or more predecessors, so anomalies should be 0.");
    }

    @Test
    void testSimpleAnomalyDetectedFromTwoPrecedingTransfers() {
        List<Integer> transfers = Arrays.asList( 5, 20, 25); // 5 + 20 = 25
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(1, anomalies,
                "Transfer 25 should be flagged as anomalous because it equals 5 + 20.");
    }

    @Test
    void testAnomalyDetectedFromThreePrecedingTransfers() {
        List<Integer> transfers = Arrays.asList(1, 1, 1, 3); // 1 + 1 + 1 = 3
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(1, anomalies,
                "Transfer 3 should be anomalous because it equals the sum of the three immediately preceding transfers.");
    }

    @Test
    void testMultipleAnomaliesInSingleDay() {
        // 30 = 10 + 20
        // 60 = 10 + 20 + 30
        // 130 = 60 + 70
        List<Integer> transfers = Arrays.asList(10, 20, 30, 60, 70, 130);
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(3, anomalies,
                "Expected anomalies at 30 (10+20), 60 (10+20+30), and 130 (60+70).");
    }

    @Test
    void testNoAnomalyWhenSumRequiresNonConsecutiveTransfers() {
        // 15 equals 5 + 10 but 10 and 5 are not consecutive immediately before 15
        // 11 equals 1 + 10 but 1 and 10 are not consecutive immediately before 11
        List<Integer> transfers = Arrays.asList(1, 5, 10, 11, 15);
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(0, anomalies,
                "Neither 15 or 11 should be considered anomalous since their components are not consecutive immediately preceding transfers.");
    }

    @Test
    void testAnomaliesUsingAllFivePrecedingTransfers() {
        // 3 = 1 + 2
        // 15 = 1 + 2 + 3 + 4 + 5
        List<Integer> transfers = Arrays.asList(1, 2, 3, 4, 5, 15);
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(2, anomalies,
                "Transfers 3 and 15 should both be detected as anomalies.");
    }

    @Test
    void testIntegerMaxValueBoundaryAnomaly() {
        int nearMax = Integer.MAX_VALUE - 100;
        List<Integer> transfers = Arrays.asList( 100, nearMax, Integer.MAX_VALUE); // 100 + nearMax = MAX_VALUE
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(1, anomalies,
                "Integer.MAX_VALUE should be flagged as anomalous when it equals the sum of the two preceding transfers.");
    }

    @Test
    void testMultipleAnomaliesWithRepeatingValues() {
        // 10 = 5 + 5
        // 20 = 5 + 5 + 10
        List<Integer> transfers = Arrays.asList(5, 5, 10, 20);
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(2, anomalies,
                "Both 10 and 20 should be detected as anomalies using consecutive preceding transfers.");
    }

    @Test
    void testMultipleOverlappingAnomalies() {
        // 6 = 2 + 4
        // 10 = 4 + 6
        // 22 = 10 + 12
        List<Integer> transfers = Arrays.asList(2, 4, 6, 10, 12, 22);
        int anomalies = detector.countAnomalies(transfers);
        assertEquals(3, anomalies,
                "Expected anomalies at 6 (2+4), 10 (4+6), and 22 (10+12).");
    }

    @Test
    void testComplexGeneratedScenario() {
        int[] seed = {1, 3, 5, 2, 7, 3, 7, 2, 7, 3, 8, 3, 4, 6, 9, 2, 1, 10, 3, 14, 16, 25};
        List<Integer> transfers = new ArrayList<>();

        transfers.add(seed[0]);
        // Generate three elements that follow the increasing order and whose third element is the sum of the other two
        for (int i = 3 ; i < seed.length; i = i+3) {
            transfers.add(transfers.get(i-3)+seed[i-2]);
            transfers.add(transfers.get(i-3)+seed[i-2]+seed[i-1]);
            transfers.add(transfers.get(i-1)+transfers.get(i-2));
        }

        int anomalies = detector.countAnomalies(transfers);
        assertEquals((seed.length-1)/3, anomalies,
                "Mismatch between expected anomalies for elements generated by the seed.");
    }

    @Test
    void testLargeNumbersComplexGeneratedScenario() {
        int[] seed = {12, 335, 54532, 224467, 74524, 324, 757, 22435, 7875, 34679, 835678, 3357,
                47899, 689707, 93524, 275, 174, 10342, 3434, 14424, 12426, 28845};
        List<Integer> transfers = new ArrayList<>();

        transfers.add(seed[0]);
        // Generate three elements that follow the increasing order and whose third element is the sum of the other two
        for (int i = 3 ; i < seed.length; i = i+3) {
            transfers.add(transfers.get(i-3)+seed[i-2]);
            transfers.add(transfers.get(i-3)+seed[i-2]+seed[i-1]);
            transfers.add(transfers.get(i-1)+transfers.get(i-2));
        }

        int anomalies = detector.countAnomalies(transfers);
        assertEquals((seed.length-1)/3, anomalies,
                "Mismatch between expected anomalies for elements generated by the seed.");
    }

    // ---------------- Invalid inputs ------------------

    @Test
    void testNullTransferListThrowsException() {
        assertThrows(NullPointerException.class,
                () -> detector.countAnomalies(null),
                "Passing null as transfer list should throw NullPointerException.");
    }

    @Test
    void testNullElementTransferListThrowsException() {
        List<Integer> transfers = Arrays.asList(1, 2, 3, 4, null, 6);
        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomalies(transfers),
                "Passing a null element on transfer list should throw IllegalArgumentException.");
    }

    @Test
    void testZeroOrNegativeElementTransferListThrowsException() {
        List<Integer> transfers1 = Arrays.asList(0, 1, 2, 3, 4, 6);
        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomalies(transfers1),
                "Passing zero element on transfer list should throw IllegalArgumentException.");

        List<Integer> transfers2 = Arrays.asList(-1, 1, 2, 3, 4, 6);
        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomalies(transfers2),
                "Passing negative element on transfer list should throw IllegalArgumentException.");
    }

    @Test
    void testUnorderedTransferListThrowsException() {
        List<Integer> transfers1 = Arrays.asList(6, 5, 4, 3, 2, 1);
        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomalies(transfers1),
                "Passing an unordered transfer list should throw IllegalArgumentException.");

        List<Integer> transfers2 = Arrays.asList(1, 2, 4, 5, 3, 6);
        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomalies(transfers2),
                "Passing an unordered transfer list should throw IllegalArgumentException.");
    }

    // ---------- Tests for countAnomaliesPerLog(List<List<Integer>>) ----------

    @Test
    void testTypicalAggregationAcrossLogs() {
        List<List<Integer>> logs = Arrays.asList(
                Arrays.asList(5, 20, 25),              // 1 anomaly
                Arrays.asList(10, 20),                 // 0 anomalies
                Arrays.asList(1, 1, 1, 2, 3, 6)        // 3 anomalies (2, 3 and 6)
        );

        List<Integer> expected = Arrays.asList(1, 0, 3);
        List<Integer> actual = detector.countAnomaliesPerLog(logs);

        assertEquals(expected, actual,
                "Aggregated anomaly counts per log are incorrect.");
    }

    @Test
    void testEmptyOuterLogListReturnsEmptyResult() {
        List<Integer> result = detector.countAnomaliesPerLog(Collections.emptyList());
        assertTrue(result.isEmpty(),
                "An empty list of daily logs should yield an empty result list.");
    }

    @Test
    void testHandlesEmptyDailyLogWithinAggregation() {
        List<List<Integer>> logs = Arrays.asList(
                Collections.emptyList(),          // 0 anomalies
                Arrays.asList(5, 5, 10)           // 1 anomaly (5 + 5 = 10)
        );

        List<Integer> expected = Arrays.asList(0, 1);
        List<Integer> actual = detector.countAnomaliesPerLog(logs);

        assertEquals(expected, actual,
                "The detector should correctly handle empty daily logs within the aggregation.");
    }

    @Test
    void testAggregationIncludingEmptyAndBoundaryLogs() {
        int nearMax = Integer.MAX_VALUE - 1;
        List<List<Integer>> logs = Arrays.asList(
                Arrays.asList(1, nearMax, Integer.MAX_VALUE), // 1 anomaly
                Collections.emptyList(),                        // 0 anomalies
                Arrays.asList(1, 2, 3, 4, 5, 15)                // 2 anomalies
        );

        List<Integer> expected = Arrays.asList(1, 0, 2);
        List<Integer> actual = detector.countAnomaliesPerLog(logs);

        assertEquals(expected, actual,
                "Aggregation should correctly compute anomalies including empty logs and boundary values.");
    }

    @Test
    void testAggregationAllZeroAnomalies() {
        List<List<Integer>> logs = Arrays.asList(
                Collections.singletonList(100),  // single transfer, 0 anomalies
                Arrays.asList(50, 60),           // two transfers, 0 anomalies
                Collections.emptyList()          // empty log, 0 anomalies
        );

        List<Integer> expected = Arrays.asList(0, 0, 0);
        List<Integer> actual = detector.countAnomaliesPerLog(logs);

        assertEquals(expected, actual,
                "All logs in this test case should report zero anomalies.");
    }

    @Test
    void testNullOuterLogListThrowsException() {
        assertThrows(NullPointerException.class,
                () -> detector.countAnomaliesPerLog(null),
                "Passing null as the list of logs should throw NullPointerException.");
    }

    @Test
    void testNullInnerDailyLogThrowsException() {
        List<List<Integer>> logs = Arrays.asList(
                Arrays.asList(1, 2, 3),
                null
        );

        assertThrows(NullPointerException.class,
                () -> detector.countAnomaliesPerLog(logs),
                "Daily logs containing null should cause NullPointerException.");
    }

    @Test
    void testNullElementInInnerDailyLogThrowsException() {
        List<List<Integer>> logs = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(4, 5, null),
                Arrays.asList(2, 3, 4)
        );

        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomaliesPerLog(logs),
                "Daily logs containing a null element in a log should cause IllegalArgumentException.");
    }

    @Test
    void testZeroOrNegativeElementInInnerDailyLogThrowsException() {
        List<List<Integer>> logs1 = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(-4, 5, 6),
                Arrays.asList(2, 3, 4)
        );

        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomaliesPerLog(logs1),
                "Daily logs containing a negative element in a log should cause IllegalArgumentException.");

        List<List<Integer>> logs2 = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(4, 5, 6),
                Arrays.asList(0, 3, 4)
        );

        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomaliesPerLog(logs2),
                "Daily logs containing a zero element in a log should cause IllegalArgumentException.");
    }

    @Test
    void testUnorderedInnerDailyLogThrowsException() {
        List<List<Integer>> logs1 = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(6, 5, 4),
                Arrays.asList(2, 3, 4)
        );

        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomaliesPerLog(logs1),
                "Daily logs containing an unordered log should cause IllegalArgumentException.");

        List<List<Integer>> logs2 = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(4, 5, 6),
                Arrays.asList(1, 3, 4, 2)
        );

        assertThrows(IllegalArgumentException.class,
                () -> detector.countAnomaliesPerLog(logs2),
                "Daily logs containing an unordered log should cause IllegalArgumentException.");
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(TransactionAnomalyDetectorTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}