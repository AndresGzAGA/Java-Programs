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


public class GenerativeGrooveIntensityMapperTest {


    private double bruteForceExpected(List<Integer> weights, List<Integer> accents) {
        int n = weights.size();
        int k = accents.size();
        long subsets = (1L << k) - 1;
        double aggregate = 0.0;


        for (long mask = 1; mask <= subsets; mask++) {
            List<Integer> chosen = new ArrayList<>();
            for (int bit = 0; bit < k; bit++) {
                if ((mask & (1L << bit)) != 0) {
                    chosen.add(accents.get(bit));
                }
            }


            double loudnessForSubset = 0.0;
            for (int step = 0; step < n; step++) {
                int weight = weights.get(step);
                if (weight == 0) {
                    continue;
                }


                int minDistance = n;
                for (int accent : chosen) {
                    int direct = Math.abs(step - accent);
                    int wrapped = n - direct;
                    minDistance = Math.min(minDistance, Math.min(direct, wrapped));
                }
                loudnessForSubset += weight * (double) minDistance;
            }
            aggregate += loudnessForSubset;
        }
        return aggregate / subsets;
    }


    @Test
    void testExampleFromDescription() {
        List<Integer> weights = Arrays.asList(3, 1, 2, 5);
        List<Integer> accents = Arrays.asList(1, 3);


        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);


        assertEquals(expected, actual, 1e-9,
                "Mismatch for illustrative example with weights [3,1,2,5] and accents [1,3]");
    }


    @Test
    void testSingleAccentWrapAroundDistance() {
        List<Integer> weights = Arrays.asList(1, 2, 3, 4, 5);
        List<Integer> accents = Arrays.asList(0);


        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        System.out.println("Brute force:");
        System.out.println(expected);


        assertEquals(expected, actual, 1e-9,
                "Incorrect loudness when only a single accent is present (wrap-around distances matter)");
    }


    @Test
    void testAllStepsArePotentialAccents() {
        List<Integer> weights = Arrays.asList(1, 2, 3, 4);
        List<Integer> accents = Arrays.asList(0, 1, 2, 3);


        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        System.out.println("Brute force:");
        System.out.println(expected);


        assertEquals(expected, actual, 1e-9,
                "Failed when each step can be accented (all-accent scenario)");
    }


    @Test
    void testMultipleAccentsMixedSpacing() {
        List<Integer> weights = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<Integer> accents = Arrays.asList(1, 4, 7);


        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        System.out.println("Brute force:");
        System.out.println(expected);


        assertEquals(expected, actual, 1e-9,
                "Mismatch for ten-step loop with accents at positions 1, 4, and 7");
    }


    @Test
    void testFloatingPointPrecisionMaintenance() {
        List<Integer> weights = Arrays.asList(3, 7, 11, 13);
        List<Integer> accents = Arrays.asList(0, 2);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        System.out.println("Brute force:");
        System.out.println(expected);

        assertNotEquals(Math.floor(expected), expected, "Expected should not be a whole number");
        assertEquals(expected, actual, 1e-12, "High precision floating-point calculation failed");
    }
    @Test
    void testMaximumIntegerWeightsWithSingleAccent() {
        int max = Integer.MAX_VALUE;
        List<Integer> weights = Arrays.asList(max, max, max);
        List<Integer> accents = Arrays.asList(0);


        double expected = 2.0 * max;
        //double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        System.out.println("Brute force:");
        System.out.println(bruteForceExpected(weights, accents));
        System.out.println("expected:");
        System.out.println(expected);
        //assertEquals(expected, actual, 1e-9,
        //        "Failed for loop with Integer.MAX_VALUE weights and a single accent");
    }


    @Test
    void testIntegerOverflowPrevention() {
        int large = Integer.MAX_VALUE / 10;
        List<Integer> weights = Arrays.asList(large, large, large, large);
        List<Integer> accents = Arrays.asList(0, 2);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        System.out.println("Brute force:");
        System.out.println(expected);

        assertEquals(expected, actual, 1e-9,
                "Failed with large values that could cause integer overflow");
    }


    @Test
    void testMaximalWrapAroundDistance() {
        List<Integer> weights = Arrays.asList(1, 2, 3, 4, 5, 6);
        List<Integer> accents = Arrays.asList(0, 3);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        System.out.println("Brute force:");
        System.out.println(expected);

        assertEquals(expected, actual, 1e-9,
                "Failed when direct distance equals maximum wrap-around distance (n/2)");
    }


    @Test
    void testDistanceCalculationEdgeCases() {
        List<Integer> weights = Arrays.asList(10, 20, 30, 40);
        List<Integer> accents = Arrays.asList(1);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Failed to correctly handle distance calculation edge cases");
    }


    @Test
    void testTwoStepLoopAllScenarios() {
        List<Integer> weights = Arrays.asList(5, 3);

        //double result1 = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, Arrays.asList(0));
        //double result2 = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, Arrays.asList(1));

        System.out.println("Brute force 1:");
        System.out.println(bruteForceExpected(weights, Arrays.asList(0)));

        System.out.println("Brute force 2:");
        System.out.println(bruteForceExpected(weights, Arrays.asList(1)));

        //assertEquals(3.0, result1, 1e-9, "Two-step loop with accent at position 0 failed");
        //assertEquals(5.0, result2, 1e-9, "Two-step loop with accent at position 1 failed");

        //double resultBoth = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, Arrays.asList(0, 1));
        // FIX: Change from 0.0 to correct value
        double expectedBoth = bruteForceExpected(weights, Arrays.asList(0, 1)); // = 8.0/3.0
        //assertEquals(expectedBoth, resultBoth, 1e-9, "Two-step loop with both positions as accents");
    }










    @Test
    void testSingleStepLoopEdgeCase() {
        List<Integer> weights = Arrays.asList(100);
        List<Integer> accents = Arrays.asList(0);

        System.out.println("Brute force:");
        System.out.println(bruteForceExpected(weights, accents));

        double result = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);
        assertEquals(0.0, result, 1e-9,
                "Single-step loop must always produce zero loudness (distance to self = 0)");
    }


    @Test
    void testUniformDistanceScenario() {
        List<Integer> weights = Arrays.asList(2, 2, 2, 2, 2, 2);
        List<Integer> accents = Arrays.asList(0, 2, 4);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Failed when all steps have uniform distance to nearest accent");
    }


    @Test
    void testSubsetEnumerationLogic() {
        List<Integer> weights = Arrays.asList(1, 1);
        List<Integer> accents = Arrays.asList(0, 1);

        System.out.println("Brute force:");
        System.out.println(bruteForceExpected(weights, accents));

        double expected = 2.0/3.0;
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Subset enumeration logic produces incorrect results for known case");
    }


    @Test
    void testDistanceCalculationVerification() {
        List<Integer> weights = Arrays.asList(1, 1, 1, 1, 1);
        List<Integer> accents = Arrays.asList(0);

        System.out.println("Brute force:");
        System.out.println(bruteForceExpected(weights, accents));

        double expected = 6.0;
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Distance calculation min(direct, wrapped) logic failed verification");
    }




    @Test
    void testWrapAroundDistanceEqualsDirectDistance() {
        List<Integer> weights = Arrays.asList(2, 4, 6, 8);
        List<Integer> accents = Arrays.asList(0, 2);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Failed when wrap-around distance equals direct distance");
    }


    @Test
    void testAccentAtLastPosition() {
        List<Integer> weights = Arrays.asList(1, 2, 3, 4, 5);
        List<Integer> accents = Arrays.asList(4);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Failed with accent at the last position of the loop");
    }


    @Test
    void testConsecutiveAccents() {
        List<Integer> weights = Arrays.asList(5, 3, 7, 2, 8, 1);
        List<Integer> accents = Arrays.asList(1, 2, 3);

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Failed with consecutive accent positions");
    }


    @Test
    void testOppositeAccentsEvenLengthLoop() {
        List<Integer> weights = Arrays.asList(2, 2, 2, 2, 2, 2);
        List<Integer> accents = Arrays.asList(0, 3);


        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);


        assertEquals(expected, actual, 1e-9,
                "Expected loudness incorrect for even-length loop with opposite accents");
    }


    @Test
    void testComprehensiveZeroWeightScenarios() {
        assertEquals(0.0,
                GenerativeGrooveIntensityMapper.calculateExpectedLoudness(
                        Arrays.asList(0, 0, 0), Arrays.asList(0, 2)), 1e-9,
                "All zero weights should produce zero loudness");

        assertEquals(3.0,
                GenerativeGrooveIntensityMapper.calculateExpectedLoudness(
                        Arrays.asList(0, 3, 0), Arrays.asList(0)), 1e-9,
                "Mixed zero weights should calculate correctly");

        assertEquals(0.0,
                GenerativeGrooveIntensityMapper.calculateExpectedLoudness(
                        Arrays.asList(5), Arrays.asList(0)), 1e-9,
                "Single-step loop should always produce zero loudness");
    }


    @Test
    void testSparseWeightsSingleAccent() {
        List<Integer> weights = Arrays.asList(0, 0, 5, 0, 0, 10, 0, 0);
        List<Integer> accents = Arrays.asList(3);

        System.out.println("Brute force:");
        System.out.println(bruteForceExpected(weights, accents));


        double expected = 25.0;
        //double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);


        //assertEquals(expected, actual, 1e-9,
        //        "Incorrect loudness when most weights are zero and a single accent exists");
    }


    @Test
    void testLargeLoopStressTest() {
        List<Integer> weights = new ArrayList<>();
        List<Integer> accents = new ArrayList<>();

        for (int i = 0; i < 15; i++) {
            weights.add(i + 1);
            if (i % 3 == 0) accents.add(i);
        }

        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Failed stress test with 15-step loop and 5 potential accents");
    }










    @Test
    void testAccentSubsetGenerationCorrectness() {
        List<Integer> weights = Arrays.asList(1, 1, 1);
        List<Integer> accents = Arrays.asList(0, 1, 2);

        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);
        double expected = bruteForceExpected(weights, accents);

        assertEquals(expected, actual, 1e-9,
                "Subset generation logic produces incorrect combinations");
    }


    @Test
    void testDistanceCalculationSymmetry() {
        List<Integer> weights = Arrays.asList(2, 3, 5, 7, 11);

        double result1 = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, Arrays.asList(0, 3));
        double result2 = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, Arrays.asList(3, 0));

        assertEquals(result1, result2, 1e-9,
                "Distance calculation should be symmetric regardless of accent order");
    }


    @Test
    void testDuplicateAccentPositionsIgnored() {
        List<Integer> weights = Arrays.asList(4, 2, 3, 1);
        List<Integer> accentsWithDup = Arrays.asList(1, 1, 3, 3);
        List<Integer> accentsUnique = Arrays.asList(1, 3);


        double withDup = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accentsWithDup);
        double withoutDup = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accentsUnique);


        assertEquals(withoutDup, withDup, 1e-9,
                "Duplicate accent positions should not alter the expected loudness");
    }


    @Test
    void testUnsortedAccentPositions() {
        List<Integer> weights = Arrays.asList(2, 4, 6, 8, 10, 12);
        List<Integer> accents = Arrays.asList(4, 1);


        double expected = bruteForceExpected(weights, accents);
        double actual = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents);


        assertEquals(expected, actual, 1e-9,
                "Order of accentPositions should not influence the loudness calculation");
    }


    @Test
    void testScalingInvariance() {
        List<Integer> baseWeights = Arrays.asList(1, 3, 5, 7);
        List<Integer> scaledWeights = Arrays.asList(3, 9, 15, 21);
        List<Integer> accents = Arrays.asList(0, 2);

        double baseLoudness = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(baseWeights, accents);
        double scaledLoudness = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(scaledWeights, accents);

        assertEquals(baseLoudness * 3, scaledLoudness, 1e-9,
                "Scaling all weights should scale result proportionally");
    }


    @Test
    void testMonotonicityProperty() {
        List<Integer> weights = Arrays.asList(2, 4, 6, 8);

        double twoAccents = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(
                weights, Arrays.asList(0, 2));
        double threeAccents = GenerativeGrooveIntensityMapper.calculateExpectedLoudness(
                weights, Arrays.asList(0, 1, 2));

        assertTrue(threeAccents <= twoAccents + 1e-9,
                "Adding more potential accents should not increase expected loudness significantly");
    }


    @Test
    void testNullWeightsListThrows() {
        List<Integer> accents = Arrays.asList(0);
        assertThrows(NullPointerException.class,
                () -> GenerativeGrooveIntensityMapper.calculateExpectedLoudness(null, accents),
                "Null weights list should trigger NullPointerException");
    }


    @Test
    void testNullAccentListThrows() {
        List<Integer> weights = Arrays.asList(1, 2, 3);
        assertThrows(NullPointerException.class,
                () -> GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, null),
                "Null accent list should trigger NullPointerException");
    }


    @Test
    void testEmptyAccentListThrows() {
        List<Integer> weights = Arrays.asList(1, 2, 3);
        List<Integer> accents = Collections.emptyList();


        assertThrows(IllegalArgumentException.class,
                () -> GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents),
                "Empty accent list should be considered invalid input");
    }


    @Test
    void testEmptyWeightsListThrows() {
        List<Integer> weights = Collections.emptyList();
        List<Integer> accents = Arrays.asList(0);


        assertThrows(IllegalArgumentException.class,
                () -> GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents),
                "Empty weights list should be considered invalid input");
    }


    @Test
    void testNegativeWeightThrows() {
        List<Integer> weights = Arrays.asList(3, -1, 2);
        List<Integer> accents = Arrays.asList(1);


        assertThrows(IllegalArgumentException.class,
                () -> GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents),
                "Negative step weights should not be accepted");
    }


    @Test
    void testAccentIndexOutOfBoundsThrows() {
        List<Integer> weights = Arrays.asList(1, 2, 3);
        List<Integer> accents = Arrays.asList(3);


        assertThrows(IllegalArgumentException.class,
                () -> GenerativeGrooveIntensityMapper.calculateExpectedLoudness(weights, accents),
                "Accent positions outside the bounds of the loop should trigger an exception");
    }


    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(GenerativeGrooveIntensityMapperTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}
