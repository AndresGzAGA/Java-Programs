import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
/*import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class BackupConsolidationDepthCalculatorTest {

    private static int referenceMaxMergeCount(int n) {
        if (n <= 0) throw new IllegalArgumentException("snapshotCount must be positive");
        if (n == 1) return 0;
        long prev = 1;
        long curr = 2;
        int index = 2; // index of 'curr' in sequence where F1 = 1, F2 = 2
        while (curr <= n && curr > 0) { // stop on overflow
            long next = prev + curr;
            prev = curr;
            curr = next;
            index++;
        }
        return index - 2; // index of largest Fib <= n minus 1
    }

    @ParameterizedTest(name = "snapshotCount={0} -> expectedMaxMerges={1}")
    @CsvSource({
            // Smallest valid inputs
            "1,0",
            "2,1",
            "3,2",
            // Values just before and after a transition
            "4,2",
            "5,3",
            "6,3",
            "7,3",
            "8,4",
            "9,4",
            "10,4",
            "12,4",
            // Exact Fibonacci-like transition points
            "13,5",
            "20,5",
            "21,6",
            "22,6",
            "34,7",
            "55,8",
            "89,9",
            // Arbitrary non-transition values
            "100,9",
            "1000,14"
    })
    void testMaxMergeCountVariousInputs(int snapshotCount, int expectedMaxMerge) {
        int actual = BackupConsolidationDepthCalculator.getMaxMergeCount(snapshotCount);
        assertEquals(expectedMaxMerge, actual,
                "Incorrect max merge count for snapshotCount=" + snapshotCount);
    }

    // Example from the problem statement
    @Test
    void testExampleFromProblemStatement() {
        int actual = BackupConsolidationDepthCalculator.getMaxMergeCount(9);
        assertEquals(4, actual,
                "Problem-statement example failed: expected 4 merges for 9 snapshots");
    }

    // Targeted inputs within plateaus and around boundaries
    @ParameterizedTest(name = "snapshotCount={0} -> expectedMaxMerges={1}")
    @CsvSource({
            // Inside the 8–12 plateau
            "11,4",
            // Inside the 13–20 plateau
            "14,5",
            "18,5",
            // Inside the 21–33 plateau
            "23,6",
            "31,6",
            "32,6",
            "33,6",
            // Inside the 34–54 plateau
            "35,7",
            "54,7",
            // Just before the 89 transition
            "88,8",
            // Boundary value 144 (next Fibonacci)
            "144,10"
    })
    void testAdditionalSpecificInputs(int snapshotCount, int expectedMaxMerge) {
        int actual = BackupConsolidationDepthCalculator.getMaxMergeCount(snapshotCount);
        assertEquals(expectedMaxMerge, actual,
                "Incorrect max merge count for snapshotCount=" + snapshotCount);
    }

    // Validate that invalid inputs throw IllegalArgumentException
    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void testInvalidInputs(int invalidInput) {
        assertThrows(IllegalArgumentException.class,
                () -> BackupConsolidationDepthCalculator.getMaxMergeCount(invalidInput),
                "Expected IllegalArgumentException for input: " + invalidInput);
    }

    // Boundary: maximum int value should not overflow and should return correct plateau depth
    @Test
    void testMaxIntBoundary() {
        int n = Integer.MAX_VALUE; // 2_147_483_647
        int expected = referenceMaxMergeCount(n);
        int actual = BackupConsolidationDepthCalculator.getMaxMergeCount(n);
        assertEquals(expected, actual, "Incorrect depth at Integer.MAX_VALUE");
    }

    // Boundary: minimum int value (very negative) should throw
    @Test
    void testMinIntBoundaryThrows() {
        int n = Integer.MIN_VALUE; // -2_147_483_648
        assertThrows(IllegalArgumentException.class,
                () -> BackupConsolidationDepthCalculator.getMaxMergeCount(n),
                "Expected IllegalArgumentException for Integer.MIN_VALUE");
    }

    // Large Fibonacci plateau edges:
    // Sequence uses F1=1, F2=2, ..., includes 1,134,903,170 and 1,836,311,903 within int range.
    @ParameterizedTest(name = "large-edge n={0} matches reference plateau depth")
    @ValueSource(ints = {
            1_134_903_169,  // just below 1,134,903,170
            1_134_903_170,  // exact breakpoint
            1_134_903_171,  // just above
            1_836_311_902,  // just below 1,836,311,903
            1_836_311_903   // exact breakpoint (next plateau start)
    })
    void testLargeFibonacciPlateauEdges(int n) {
        int expected = referenceMaxMergeCount(n);
        int actual = BackupConsolidationDepthCalculator.getMaxMergeCount(n);
        assertEquals(expected, actual, "Mismatch at large Fibonacci plateau edge for n=" + n);
    }

    // Lightweight property-style sweep over varied values to cross-check SUT vs reference.
    @Test
    void propertyStyleSampledCrossCheck() {
        int[] samples = new int[] {
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                12, 13, 20, 21, 34, 55, 89, 144, 233, 377,
                610, 987, 1597, 2584, 4181, 6765, 10946,
                50, 99, 100, 101, 1000, 10_000, 100_000,
                1_134_903_170, 1_134_903_171, 1_836_311_903, Integer.MAX_VALUE
        };
        for (int n : samples) {
            if (n <= 0) continue;
            int expected = referenceMaxMergeCount(n);
            int actual = BackupConsolidationDepthCalculator.getMaxMergeCount(n);
            assertEquals(expected, actual, "Cross-check failed for n=" + n);
        }
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(BackupConsolidationDepthCalculatorTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}
