import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class CatalogLabelOptimizerTest {

    @Test
    public void test_minimalImbalance_noOps_perfectSequence() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 1, 2, 3);
        int k = 0;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [0,1,2,3] with k=0");
    }

    @Test
    public void test_minimalImbalance_noOps_missingZero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(1, 1, 1);
        int k = 0;
        int expected = 1;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 1 for [1,1,1] with k=0");
    }

    @Test
    public void test_minimalImbalance_canReachZero_withOneChange() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 2, 2, 3);
        int k = 1;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [0,2,2,3] with k=1");
    }

    @Test
    public void test_minimalImbalance_reduceDistinct_or_increaseMex_oneOp() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 1, 8, 9);
        int k = 1;
        int expected = 1;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 1 for [0,1,8,9] with k=1");
    }

    @Test
    public void test_minimalImbalance_allSame_highK_enoughToZero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(5, 5, 5);
        int k = 10;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [5,5,5] with k=10");
    }

    @Test
    public void test_minimalImbalance_allSame_limitedK_cannotZero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(4, 4, 4, 4);
        int k = 2;
        int expected = 1;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 1 for [4,4,4,4] with k=2");
    }

    @Test
    public void test_minimalImbalance_withEmptyList() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Collections.emptyList();
        int k = 5;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [] with k=5");
    }

    @Test
    public void test_minimalImbalance_alreadyMinimumBalanced_willNotGoNegative() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 0, 0);
        int k = 10;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [0,0,0] with k=10");
    }

    @Test
    public void test_minimalImbalance_singleElement_zero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(1000);
        int k = 1;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [1000] with k=1");
    }

    @Test
    public void test_minimalImbalance_convertNonZeroToAchieveBetter() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(1, 2, 3);
        int k = 1;
        int expected = 0; // Change one to 0 to get {0,1,2} -> U=3, M=3
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [1,2,3] with k=1");
    }

    @Test
    public void test_minimalImbalance_largeValues_moderateK() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(100, 1121, 1342, 13013);
        int k = 2;
        int expected = 2;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 2 for [100, 1121, 1342, 13013] with k=2");
    }

    @Test
    public void test_minimalImbalance_fillGap_toZero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 0, 1, 3);
        int k = 1;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [0,0,1,3] with k=1");
    }

    @Test
    public void test_minimalImbalanceForAll_variedSnapshots() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();

        List<List<Integer>> snapshots = Arrays.asList(
                Arrays.asList(0, 1, 2, 10),
                Arrays.asList(1, 1, 1),
                Arrays.asList(0, 20, 20, 3),
                Arrays.asList(5, 5, 5),
                Collections.emptyList()
        );
        List<Integer> budgets = Arrays.asList(1, 0, 2, 2, 0);

        List<Integer> expected = Arrays.asList(0, 1, 0, 1, 0);
        List<Integer> actual = optimizer.minimalImbalanceForAll(snapshots, budgets);
        assertIterableEquals(expected, actual, "Batch results mismatch for varied snapshots and budgets");
    }

    @Test
    public void test_minimalImbalanceForAll_consistencyWithSingleCall() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();

        List<Integer> labels = Arrays.asList(0, 1, 8, 9);
        int k = 1;
        int single = optimizer.minimalImbalance(labels, k);

        int batch = optimizer.minimalImbalanceForAll(
                Collections.singletonList(labels),
                Collections.singletonList(k)
        ).get(0);

        assertEquals(single, batch, "Batch result should equal single-call result for identical input");
    }

    // ADDITIONAL TESTS

    @Test
    public void test_minimalImbalance_largeBudgetNotNecessary() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(1,5,7,2,5,9);
        int k = Integer.MAX_VALUE;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for large budget");
    }

    @Test
    public void test_minimalImbalance_largeLabels() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(Integer.MAX_VALUE,Integer.MAX_VALUE-1,Integer.MAX_VALUE,Integer.MAX_VALUE,Integer.MAX_VALUE-2);
        int k = 2;
        int expected = 1;
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 1 for large labels");
    }

    @Test
    public void test_minimalImbalance_singleElement_nonZero_oneOp() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(7);
        int k = 1;
        int expected = 0; // Change 7->0 => U=1, M=1
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [7] with k=1");
    }

    @Test
    public void test_minimalImbalance_fillMultipleGaps_twoOps_toZero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 0, 0, 5, 6);
        int k = 2;
        int expected = 0; // Make 5->1 and 6->2 to get {0,1,2}
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [0,0,0,5,6] with k=2");
    }

    @Test
    public void test_minimalImbalance_optimalChoiceOfChange_oneOp_yieldsZero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(1, 2, 2, 2);
        int k = 1;
        int expected = 0; // Change a 2->0 to achieve mex=3 and U=3
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [1,2,2,2] with k=1");
    }

    @Test
    public void test_minimalImbalance_reduceDistinct_only_usingRelabels() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 1, 2, 10, 11);
        int k = 2;
        int expected = 0; // Relabel 10,11 to existing small labels to reduce U to 3 with mex=3
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [0,1,2,10,11] with k=2");
    }

    @Test
    public void test_minimalImbalance_moderateSet_twoOps_lowImbalance() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 3, 5, 7, 9);
        int k = 2;
        int expected = 1; // Make 5->1 and 7->2 so mex=4 and U becomes 5 => imbalance 1
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 1 for [0,3,5,7,9] with k=2");
    }

    @Test
    public void test_minimalImbalance_increaseDistinctToMatchMex_twoOps_zero() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(2, 2, 3, 3);
        int k = 2;
        int expected = 0; // Relabel one 2->0 and one 3->1 to get {0,1,2,3} so U=4, M=4
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [2,2,3,3] with k=2");
    }

    @Test
    public void test_minimalImbalance_largeMaxValue_noOps() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(Integer.MAX_VALUE, 0);
        int k = 0;
        int expected = 1; // U=2, M=1
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 1 for [MAX_VALUE,0] with k=0");
    }

    @Test
    public void test_minimalImbalance_largeMaxValue_oneOp() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(Integer.MAX_VALUE, 0);
        int k = 1;
        int expected = 0; // Change MAX_VALUE->1 to get {0,1}
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 0 for [MAX_VALUE,0] with k=1");
    }

    @Test
    public void test_minimalImbalance_manySame_threeOps_stillOne() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(5, 5, 5, 5, 5);
        int k = 3;
        int expected = 1; // Best achievable imbalance is 1 with 3 changes
        int actual = optimizer.minimalImbalance(labels, k);
        assertEquals(expected, actual, "Expected imbalance 1 for five 5s with k=3");
    }

    @Test
    public void test_minimalImbalanceForAll_emptyInputs_returnsEmptyList() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();

        List<List<Integer>> snapshots = Collections.emptyList();
        List<Integer> budgets = Collections.emptyList();

        List<Integer> actual = optimizer.minimalImbalanceForAll(snapshots, budgets);
        assertTrue(actual.isEmpty(), "Expected empty result list for empty inputs");
    }

    @Test
    public void test_minimalImbalanceForAll_complexVariety_includingMaxValue() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();

        List<List<Integer>> snapshots = Arrays.asList(
                Arrays.asList(1, 2, 2, 2),
                Arrays.asList(0, 3, 5, 7, 9),
                Arrays.asList(Integer.MAX_VALUE, 0),
                Collections.emptyList(),
                Arrays.asList(0, 1, 2, 10, 11)
        );
        List<Integer> budgets = Arrays.asList(1, 2, 1, 10, 2);

        List<Integer> expected = Arrays.asList(0, 1, 0, 0, 0);
        List<Integer> actual = optimizer.minimalImbalanceForAll(snapshots, budgets);
        assertIterableEquals(expected, actual, "Batch results mismatch for complex variety including MAX_VALUE");
    }

    // Validation and error handling tests

    @Test
    public void test_minimalImbalance_nullLabels_throwsNullPointerException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        assertThrows(NullPointerException.class, () -> optimizer.minimalImbalance(null, 0),
                "Expected NullPointerException for null labels");
    }

    @Test
    public void test_minimalImbalance_negativeBudget_throwsIllegalArgumentException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 1, 2);
        assertThrows(IllegalArgumentException.class, () -> optimizer.minimalImbalance(labels, -1),
                "Expected IllegalArgumentException for negative budget");
    }

    @Test
    public void test_minimalImbalance_labelsContainNull_throwsNullPointerException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, null, 2);
        assertThrows(NullPointerException.class, () -> optimizer.minimalImbalance(labels, 1),
                "Expected NullPointerException when labels contain null");
    }

    @Test
    public void test_minimalImbalanceForAll_nullSnapshots_throwsNullPointerException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> budgets = Collections.singletonList(0);
        assertThrows(NullPointerException.class, () -> optimizer.minimalImbalanceForAll(null, budgets),
                "Expected NullPointerException for null snapshots list");
    }

    @Test
    public void test_minimalImbalanceForAll_nullBudgets_throwsNullPointerException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<List<Integer>> snapshots = Collections.singletonList(Collections.singletonList(0));
        assertThrows(NullPointerException.class, () -> optimizer.minimalImbalanceForAll(snapshots, null),
                "Expected NullPointerException for null budgets list");
    }

    @Test
    public void test_minimalImbalanceForAll_mismatchedSizes_throwsIllegalArgumentException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<List<Integer>> snapshots = Arrays.asList(Collections.singletonList(0), Collections.singletonList(1));
        List<Integer> budgets = Collections.singletonList(0);
        assertThrows(IllegalArgumentException.class, () -> optimizer.minimalImbalanceForAll(snapshots, budgets),
                "Expected IllegalArgumentException for mismatched sizes of snapshots and budgets");
    }

    @Test
    public void test_minimalImbalanceForAll_snapshotContainsNull_throwsNullPointerException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        // List<List<Integer>> snapshots = Arrays.asList(null);
        List<List<Integer>> snapshots = Arrays.asList((List<Integer>) null);
        List<Integer> budgets = Arrays.asList(0);
        assertThrows(NullPointerException.class, () -> optimizer.minimalImbalanceForAll(snapshots, budgets),
                "Expected NullPointerException when a snapshot is null");
    }

    @Test
    public void test_minimalImbalanceForAll_budgetsContainNull_throwsNullPointerException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<List<Integer>> snapshots = Arrays.asList(Collections.singletonList(0));
        List<Integer> budgets = Arrays.asList((Integer) null);
        assertThrows(NullPointerException.class, () -> optimizer.minimalImbalanceForAll(snapshots, budgets),
                "Expected NullPointerException when a budget entry is null");
    }

    @Test
    public void test_minimalImbalanceForAll_negativeBudgetInList_throwsIllegalArgumentException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<List<Integer>> snapshots = Arrays.asList(Collections.singletonList(0));
        List<Integer> budgets = Arrays.asList(-1);
        assertThrows(IllegalArgumentException.class, () -> optimizer.minimalImbalanceForAll(snapshots, budgets),
                "Expected IllegalArgumentException for negative budget in list");
    }

    @Test
    public void test_minimalImbalanceForAll_snapshotWithNullLabel_throwsNullPointerException() {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<List<Integer>> snapshots = Arrays.asList(Arrays.asList(0, null, 2));
        List<Integer> budgets = Arrays.asList(1);
        assertThrows(NullPointerException.class, () -> optimizer.minimalImbalanceForAll(snapshots, budgets),
                "Expected NullPointerException when a snapshot contains a null label");
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(CatalogLabelOptimizerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}