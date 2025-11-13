import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class PlasmidSymmetryOptimizerTest {

    // ------------------------------------------------------------------------
    // Basic correctness with small inventories
    // ------------------------------------------------------------------------

    @Test
    void testBasicSymmetriesWithDistinctFragments() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        List<Integer> symmetries = List.of(1, 2, 3, 4);
        List<Integer> expected   = List.of(1, 2, 3, 4);

        List<Integer> actual = optimizer.getMaxSymmetricLengths("ACGT", symmetries);

        assertEquals(expected, actual,
                "Failed basic test with inventory 'ACGT' and symmetries [1,2,3,4]");
    }

    @Test
    void testSymmetryValuesLargerThanInventory() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        List<Integer> symmetries = List.of(4, 5);
        List<Integer> expected   = List.of(2, 1);

        List<Integer> actual = optimizer.getMaxSymmetricLengths("ACG", symmetries);

        assertEquals(expected, actual,
                "Symmetries larger than inventory length can still yield non-zero lengths due to rotation modulo n");
    }

    @Test
    void testEmptyInventoryProducesAllZeros() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        List<Integer> symmetries = List.of(1, 2, 5);
        List<Integer> expected   = List.of(0, 0, 0);

        List<Integer> actual = optimizer.getMaxSymmetricLengths("", symmetries);

        assertEquals(expected, actual,
                "Empty inventory should produce 0 for every symmetry query");
    }

    // ------------------------------------------------------------------------
    // Inventories with balanced or single nucleotide distributions
    // ------------------------------------------------------------------------

    @Test
    void testLargeBalancedInventoryMultipleSymmetries() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory          = "AAAACCCCGGGGTTTT";
        List<Integer> symmetries  = List.of(1, 2, 4, 8, 16);
        List<Integer> expected    = List.of(4, 8, 16, 16, 16);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Incorrect results for balanced inventory of length 16 with diverse symmetry values");
    }

    @Test
    void testSingleNucleotideInventory() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "AAAAAA";
        List<Integer> symmetries = List.of(1, 2, 3, 6);
        List<Integer> expected   = List.of(6, 6, 6, 6);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "All symmetries should be able to consume the full inventory when only one nucleotide type exists");
    }

    @Test
    void testMaximizesOverLForK6() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "AAAACCCCGGGGTTTT";
        List<Integer> symmetries = List.of(6);
        List<Integer> expected = List.of(12);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "Must maximize over all L; best is L=2 with d=6, not L=1.");
    }

    @Test
    void testVeryLargeKReturnsFullLengthViaSmallDivisor() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "ACGTACGT";
        int k = 1_000_000_012;
        List<Integer> symmetries = List.of(k);
        List<Integer> expected = List.of(8);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "Should reach full N by pairing L=2 with divisor d=4 of large k.");
    }

    @Test
    void testFloorStepTransitionDrivesOptimumForK4() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "AAAAACCCG";
        List<Integer> symmetries = List.of(4);
        List<Integer> expected = List.of(6);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "Optimum occurs at the floor step (L=3), not at L=1 or L=2.");
    }


    // ------------------------------------------------------------------------
    // Symmetry-specific behaviour
    // ------------------------------------------------------------------------

    @Test
    void testSymmetryOneEqualsMostCommonNucleotideCount() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "AAGTTC";
        List<Integer> symmetries = List.of(1);
        List<Integer> expected   = List.of(2);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "For k=1, the longest plasmid length should equal the maximum single-nucleotide frequency");
    }

    @Test
    void testDuplicateQueriesMaintainOrder() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory          = "ACGTACGT";
        List<Integer> symmetries  = List.of(2, 2, 4);
        List<Integer> expected    = List.of(4, 4, 8);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Output list must correspond element-wise to the input query list, including duplicates");
    }

    // ------------------------------------------------------------------------
    // EDGE CASE & CRITICAL PATH TESTS
    // ------------------------------------------------------------------------

    @Test
    void testNonDivisorKOnBalancedInventory() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "AAAAAAAACCCCCCCCGGGGGGGGTTTTTTTT";
        List<Integer> symmetries = List.of(5, 7);
        List<Integer> expected   = List.of(20, 28);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Failed on inventory length 32 with non-divisor symmetries 5 and 7");
    }

    @Test
    void testTwoNucleotideInventory() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "AAAAATTTTT";
        List<Integer> symmetries = List.of(4, 8, 10);
        List<Integer> expected   = List.of(10, 10, 10);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Incorrect handling of inventory with only two nucleotide types");
    }

    @Test
    void testVeryLargeKReturnsOne() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "ACGT";
        List<Integer> symmetries = List.of(Integer.MAX_VALUE);
        List<Integer> expected   = List.of(1);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Even for very large k, n=1 is feasible since a 1-length ring is invariant under any rotation");
    }

    @Test
    void testDifferentSymmetriesYieldSameResult() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "AAAACCCGG";
        List<Integer> symmetries = List.of(2, 3, 6);
        List<Integer> expected   = List.of(6, 6, 6);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Symmetries 2, 3, and 6 should all produce the same maximum length of 6 for this inventory");
    }

    @Test
    void testEmptySymmetryListReturnsEmpty() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "ACGTACGT";
        List<Integer> symmetries = List.of();

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertTrue(actual.isEmpty(),
                "An empty symmetry query list should result in an empty result list");
    }

    @Test
    void testGcdDrivenSymmetryLowerThanInventory() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "AAACCCGGG";
        List<Integer> symmetries = List.of(4);
        List<Integer> expected   = List.of(6);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Failed to correctly compute maximum length when symmetry requires grouping by gcd");
    }

    @Test
    void testInsufficientPairsLimitsSymmetryLength() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();

        String inventory         = "AAC";
        List<Integer> symmetries = List.of(2);
        List<Integer> expected   = List.of(2);

        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);

        assertEquals(expected, actual,
                "Method should return the longest constructible length even when full pairs are unavailable");
    }

    @Test
    void testKZeroReturnsFullInventoryLength() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "ACGTAC";
        List<Integer> symmetries = List.of(0);
        List<Integer> expected = List.of(6);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "k=0 should yield full inventory length (identity rotation).");
    }

    @Test
    void testNegativeKThrowsIllegalArgumentException() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        assertThrows(IllegalArgumentException.class,
                () -> optimizer.getMaxSymmetricLengths("AC", List.of(-1)),
                "Negative symmetry k should be rejected with IllegalArgumentException");
    }

    @Test
    void testPrimeKForcesUnaryMaxFrequency() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "AACCGG";
        List<Integer> symmetries = List.of(13);
        List<Integer> expected = List.of(2);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "For prime/coprime k>N, max length equals the highest single-letter count.");
    }


    @Test
    void testTwoFragmentOddEvenBehavior() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "AT";
        List<Integer> symmetries = List.of(1, 2, 3);
        List<Integer> expected   = List.of(1, 2, 1);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "Two-fragment minimal case must show odd/even k behavior [1,2,1].");
    }

    @Test
    void testSingleFragmentInventoryAcrossArbitraryK() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "A";
        List<Integer> symmetries = List.of(1, 2, 3, 1_000_000_007);
        List<Integer> expected   = List.of(1, 1, 1, 1);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "Single-fragment inventories must return 1 for any k.");
    }

    @Test
    void testSkewedCountsUnaryBeatsMulticycle() {
        PlasmidSymmetryOptimizer optimizer = new PlasmidSymmetryOptimizer();
        String inventory = "AAAAAAAT";
        List<Integer> symmetries = List.of(2, 3);
        List<Integer> expected   = List.of(7, 7);
        List<Integer> actual = optimizer.getMaxSymmetricLengths(inventory, symmetries);
        assertEquals(expected, actual, "Skewed counts should favor the unary solution where it yields longer rings.");
    }


    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(PlasmidSymmetryOptimizerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}