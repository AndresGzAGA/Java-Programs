import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
/* import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class CircularTest {

    private CircularArithmeticSequenceValidator validator;

    @BeforeEach
    public void setUp() {
        validator = new CircularArithmeticSequenceValidator();
    }

    @Test
    public void testExample1_CounterclockwiseTraversal() {
        int[] p = {1, 3, 5, 2, 4};
        boolean result = validator.canTraverse(p, 2);
        assertTrue(result, "Failed for p=" + Arrays.toString(p) + ", k=2: expected true but got false");
    }

    @Test
    public void testExample2_CounterclockwiseTraversal() {
        int[] p = {3, 2, 1, 4};
        boolean result = validator.canTraverse(p, 1);
        assertTrue(result, "Failed for p=" + Arrays.toString(p) + ", k=1: expected true but got false");
    }

    @Test
    public void testExample3_NoValidTraversal() {
        int[] p = {2, 4, 6, 1, 3, 5};
        boolean result = validator.canTraverse(p, 2);
        assertFalse(result, "Failed for p=" + Arrays.toString(p) + ", k=2: expected false but got true");
    }

    @Test
    public void testExample4_ClockwiseTraversal() {
        int[] p = {1, 4, 7, 3, 6, 2, 5};
        boolean result = validator.canTraverse(p, 3);
        assertTrue(result, "Failed for p=" + Arrays.toString(p) + ", k=3: expected true but got false");
    }

    @Test
    public void testExample5_NoTraversalStepTooLarge() {
        int[] p = {5, 1, 2, 3, 4};
        boolean result = validator.canTraverse(p, 4);
        assertFalse(result, "Failed for p=" + Arrays.toString(p) + ", k=4: expected false but got true");
    }

    @Test
    public void testEdgeCase_n2_p12() {
        int[] p = {1, 2};
        boolean result = validator.canTraverse(p, 1);
        assertTrue(result, "Failed for p=[1,2], k=1: expected true but got false");
    }

    @Test
    public void testEdgeCase_n2_p21() {
        int[] p = {2, 1};
        boolean result = validator.canTraverse(p, 1);
        assertTrue(result, "Failed for p=[2,1], k=1: expected true but got false");
    }

    @Test
    public void testAllPermutations_n3_k1() {
        int[][] perms = {
                {1, 2, 3}, {1, 3, 2}, {2, 1, 3},
                {2, 3, 1}, {3, 1, 2}, {3, 2, 1}
        };
        for (int[] p : perms) {
            boolean result = validator.canTraverse(p, 1);
            assertTrue(result, "Expected true for n=3, k=1, p=" + Arrays.toString(p) + " but got false");
        }
    }

    @Test
    public void testInvalidCase_n4_k2_p1324() {
        int[] p = {1, 3, 2, 4};
        boolean result = validator.canTraverse(p, 2);
        assertFalse(result, "Failed for p=[1,3,2,4], k=2: expected false but got true");
    }

    @Test
    public void testInvalidCase_n6_k3_sorted() {
        int[] p = {1, 2, 3, 4, 5, 6};
        boolean result = validator.canTraverse(p, 3);
        assertFalse(result, "Failed for p=[1,2,3,4,5,6], k=3: expected false but got true");
    }

    @Test
    public void testLargeValidCase_n10_k3() {
        int[] p = {1, 8, 5, 2, 9, 6, 3, 10, 7, 4};
        boolean result = validator.canTraverse(p, 3);
        assertTrue(result, "Failed for large n=10, p=" + Arrays.toString(p) + ", k=3: expected true but got false");
    }

    @Test
    public void testLargeInvalidCase_n10_k3_sorted() {
        int[] p = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        boolean result = validator.canTraverse(p, 3);
        assertFalse(result, "Failed for large n=10 sorted p, k=3: expected false but got true");
    }

    @Test
    public void testSortedAscending_n5_k4_traverseNminus1() {
        int[] p = {1, 2, 3, 4, 5};
        boolean result = validator.canTraverse(p, 4);
        assertTrue(result, "Expected true for sorted p [1,2,3,4,5] with k=4 (n-1)");
    }

    @Test
    public void testSortedAscending_n6_k5_traverseNminus1() {
        int[] p = {1, 2, 3, 4, 5, 6};
        boolean result = validator.canTraverse(p, 5);
        assertTrue(result, "Expected true for sorted p [1,2,3,4,5,6] with k=5 (n-1)");
    }

    @Test
    public void testSortedAscending_n10_k9_traverseNminus1() {
        int[] p = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        boolean result = validator.canTraverse(p, 9);
        assertTrue(result, "Expected true for sorted p [1..10] with k=9 (n-1)");
    }

    @Test
    public void testSortedAscending_n4_k2_shouldFail() {
        int[] p = {1, 2, 3, 4};
        boolean result = validator.canTraverse(p, 2);
        assertFalse(result, "Expected false for sorted p [1,2,3,4] with k=2");
    }

    @Test
    public void testSortedAscending_n5_k2_shouldFail() {
        int[] p = {1, 2, 3, 4, 5};
        boolean result = validator.canTraverse(p, 2);
        assertFalse(result, "Expected false for sorted p [1,2,3,4,5] with k=2");
    }

    @Test
    public void testKOne_n4_nonSorted_shouldFail() {
        int[] p = {1, 3, 2, 4};
        boolean result = validator.canTraverse(p, 1);
        assertFalse(result, "Expected false for n=4, k=1, p=[1,3,2,4]");
    }

    @Test
    public void testStartAtLastIndex_n5_k1() {
        int[] p = {2, 3, 4, 5, 1};
        boolean result = validator.canTraverse(p, 1);
        assertTrue(result, "Expected true for n=5, k=1, p=[2,3,4,5,1]");
    }

    @Test
    public void testReverseSorted_n5_k1() {
        int[] p = {5, 4, 3, 2, 1};
        boolean result = validator.canTraverse(p, 1);
        assertTrue(result, "Expected true for reverse sorted p [5,4,3,2,1] with k=1 (counterclockwise)");
    }

    @Test
    public void testCoprimeStatic_n7_k2() {
        int[] p = {1, 5, 2, 6, 3, 7, 4};
        boolean result = validator.canTraverse(p, 2);
        assertTrue(result, "Expected true for n=7, k=2, p=" + Arrays.toString(p));
    }

    /* @Test
    public void testDynamicPermutationCoprime_n12_k5() {
        int n = 12;
        int k = 5;
        int[] p = new int[n];
        for (int i = 0; i < n; i++) {
            p[(i * (long) k) % n] = i + 1;
        }
        boolean result = validator.canTraverse(p, k);
        assertTrue(result, "Expected true for generated permutation n=12, k=5");
    }*/

    @Test
    public void testDynamicPermutationCoprime_n9_k4() {
        int n = 9;
        int k = 4;
        int[] p = new int[n];
        for (int i = 0; i < n; i++) {
            p[(i * k) % n] = i + 1;
        }
        boolean result = validator.canTraverse(p, k);
        assertTrue(result, "Expected true for generated permutation n=9, k=4");
    }

    @Test
    public void testHighN_coprime_k3_n100() {
        int n = 100;
        int k = 3;
        int[] p = new int[n];
        for (int i = 0; i < n; i++) {
            p[(i * k) % n] = i + 1;
        }
        boolean result = validator.canTraverse(p, k);
        assertTrue(result, "Expected true for generated permutation n=100, k=3");
    }

    // Main method to run tests
    public static void main(String[] args) {
        /* SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(CircularArithmeticSequenceValidatorTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1); */
    }
}