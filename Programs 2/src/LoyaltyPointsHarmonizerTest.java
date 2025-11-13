import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class LoyaltyPointsHarmonizerTest {



    @Test
    void test_applyDigitBoost_basic_behaviors() {

        assertEquals(0, LoyaltyPointsHarmonizer.applyDigitBoost(0), "0 should remain 0 (last digit 0 adds 0)");
        assertEquals(2, LoyaltyPointsHarmonizer.applyDigitBoost(1), "1 should increase by 1 to 2");
        assertEquals(10, LoyaltyPointsHarmonizer.applyDigitBoost(10), "10 should remain 10 (last digit 0 adds 0)");
        assertEquals(28, LoyaltyPointsHarmonizer.applyDigitBoost(19), "19 should increase by 9 to 28");
        assertEquals(110, LoyaltyPointsHarmonizer.applyDigitBoost(105), "105 should increase by 5 to 110");
    }

    @Test
    void test_applyDigitBoost_rejects_negative_balance() {

        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.applyDigitBoost(-1),
                "Negative balance should be rejected");
        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.applyDigitBoost(Integer.MIN_VALUE),
                "Very negative balance should be rejected");
    }

    @Test
    void test_applyDigitBoost_multiple_steps_from_last_digit_2_adds_20_over_4_steps() {
        int start = 12;
        int after1 = LoyaltyPointsHarmonizer.applyDigitBoost(start);
        int after2 = LoyaltyPointsHarmonizer.applyDigitBoost(after1);
        int after3 = LoyaltyPointsHarmonizer.applyDigitBoost(after2);
        int after4 = LoyaltyPointsHarmonizer.applyDigitBoost(after3);
        assertEquals(14, after1, "12 -> 14");
        assertEquals(18, after2, "14 -> 18");
        assertEquals(26, after3, "18 -> 26");
        assertEquals(32, after4, "26 -> 32 (total +20 over 4 steps)");
    }



    @Test
    void test_applyDigitBoost_varied_last_digits_and_large_no_overflow() {
        assertEquals(14, LoyaltyPointsHarmonizer.applyDigitBoost(12), "12 should increase by 2 to 14");
        assertEquals(46, LoyaltyPointsHarmonizer.applyDigitBoost(38), "38 should increase by 8 to 46");
        assertEquals(2147483640, LoyaltyPointsHarmonizer.applyDigitBoost(2147483640), "Max-near value ending in 0 remains unchanged");
    }



    @Test
    void test_canHarmonizeBatch_null_and_negative_inputs_rejected() {

        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatch(null),
                "Null batch should be rejected");


        List<Integer> withNegative = Arrays.asList(10, -5, 20);
        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatch(withNegative),
                "Batch containing negative balance should be rejected");
    }

    @Test
    void test_canHarmonizeBatch_null_element_rejected() {
        List<Integer> withNullElement = Arrays.asList(10, null, 20);
        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatch(withNullElement),
                "Batch containing null element should be rejected");
    }

    @Test
    void test_canHarmonizeBatch_single_and_zero_cases() {

        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(42)),
                "Single-element batch should be harmonizable");


        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(0, 0, 0)),
                "All zeros are fixed values that remain equal and should be harmonizable");


        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(0)),
                "Single zero is trivially harmonizable");


        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(0, 10, 20)),
                "Values ending with 0 are fixed values that cannot change; different fixed values cannot harmonize");
    }

    @Test
    void test_canHarmonizeBatch_five_and_zero_mix() {

        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(10, 5)),
                "5 converges to fixed value 10; should harmonize with existing fixed value 10");


        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(5, 5)),
                "Both 5s converge to the same fixed value 10; should harmonize");


        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(5, 0)),
                "5 converges to fixed value 10, 0 is fixed at value 0; different fixed values cannot harmonize");


        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(5, 15, 25)),
                "5->10, 15->20, 25->30; different fixed values cannot harmonize");
    }

    @Test
    void test_canHarmonizeBatch_non_zero_non_five_scenarios_true_cases() {

        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(7, 27)),
                "7 and 27 have overlapping residue sets and can reach common values");

        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(7, 27, 47)),
                "7, 27, 47 all have overlapping residue sets and can reach common values");

        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(1, 21)),
                "1 and 21 have overlapping residue sets and can reach common values");


        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(6, 26)),
                "6 and 26 have overlapping residue sets and can reach common values");
    }

    @Test
    void test_canHarmonizeBatch_non_zero_non_five_scenarios_false_cases() {

        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(7, 17)),
                "7 and 17 have non-overlapping residue sets and cannot reach common values");

        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(1, 2, 3)),
                "1, 2, 3 do not all have overlapping residue sets and cannot all reach common values");


        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(5, 6)),
                "5 converges to fixed value 10; 6 generates residue set that cannot reach 10; cannot harmonize");
    }

    @Test
    void test_canHarmonizeBatch_equal_values_various_endings() {
        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(7, 7, 7)), "Identical balances generate identical residue sets");
        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(10, 10, 10)), "All identical fixed values remain equal");
        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(2, 2)), "Identical balances generate identical residue sets");
    }

    @Test
    void test_canHarmonizeBatch_cycle_2_4_8_6_does_not_harmonize() {
        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(2, 4, 8, 6)),
                "2, 4, 8 have overlapping residue sets, but 6 generates non-overlapping residue set; cannot all harmonize");
    }

    @Test
    void test_canHarmonizeBatch_large_mod20_equivalence_true() {
        List<Integer> balances = Arrays.asList(1_000_001, 1_000_021, 1_000_041, 1_000_061);
        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(balances),
                "Large values that generate overlapping residue sets should harmonize");
    }

    @Test
    void test_canHarmonizeBatch_large_mod20_mismatch_false() {
        List<Integer> balances = Arrays.asList(1_000_006, 1_000_016, 1_000_026);
        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(balances),
                "Large values that generate non-overlapping residue sets should not harmonize");
    }

    @Test
    void test_canHarmonizeBatch_high_values_ending_with_zero_cannot_harmonize() {
        List<Integer> balances = Arrays.asList(2_147_483_620, 2_147_483_640);
        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(balances),
                "Different fixed values near Integer.MAX_VALUE cannot harmonize");
    }

    @Test
    void test_canHarmonizeBatch_mixed_nonZero_with_multiple_of_10_false() {
        assertFalse(LoyaltyPointsHarmonizer.canHarmonizeBatch(Arrays.asList(6, 10)),
                "6 generates residue set that cannot reach fixed value 10; cannot harmonize");
    }

    @Test
    void test_canHarmonizeBatch_input_not_mutated() {
        List<Integer> original = new ArrayList<>(Arrays.asList(6, 10));
        List<Integer> snapshot = new ArrayList<>(original);
        boolean result = LoyaltyPointsHarmonizer.canHarmonizeBatch(original);
        assertFalse(result, "6 and 10 cannot harmonize");
        assertEquals(snapshot, original, "Input list should not be mutated by canHarmonizeBatch");
    }



    @Test
    void test_canHarmonizeBatches_mixed_valid_batches() {

        List<List<Integer>> batches = Arrays.asList(
                Arrays.asList(10, 5),
                Arrays.asList(7, 17),
                Arrays.asList(7, 27, 47),
                Arrays.asList(0, 0),
                Arrays.asList(5, 15, 25)
        );

        List<Boolean> expected = Arrays.asList(true, false, true, true, false);

        List<Boolean> actual = LoyaltyPointsHarmonizer.canHarmonizeBatches(batches);

        assertNotNull(actual, "Result list should not be null");
        assertEquals(expected.size(), actual.size(), "Result list size should match input batch count");
        assertEquals(expected, actual, "Per-batch harmonization results should match expected outcomes");
    }

    @Test
    void test_canHarmonizeBatches_rejects_null_list_of_batches() {

        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatches(null),
                "A null input for the list of batches should throw an exception.");
    }

    @Test
    void test_canHarmonizeBatches_rejects_batch_that_is_null() {

        List<List<Integer>> batchesWithNull = new ArrayList<>();
        batchesWithNull.add(Arrays.asList(10, 5));
        batchesWithNull.add(null);

        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatches(batchesWithNull),
                "A batch that is null within the list of batches should be rejected.");
    }

    @Test
    void test_canHarmonizeBatches_rejects_batch_with_negative_element() {

        List<List<Integer>> batches = Arrays.asList(
                Arrays.asList(10, 5),
                Arrays.asList(3, -1)
        );

        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatches(batches),
                "A batch containing a negative balance should be rejected.");
    }

    @Test
    void test_canHarmonizeBatches_rejects_inner_batch_with_null_element() {
        List<List<Integer>> batches = new ArrayList<>();
        batches.add(Arrays.asList(10, 5));
        batches.add(Arrays.asList(1, null));
        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatches(batches),
                "Inner batch containing null element should be rejected");
    }

    @Test
    void test_canHarmonizeBatches_empty_input_returns_empty_list() {
        List<List<Integer>> batches = new ArrayList<>();
        List<Boolean> result = LoyaltyPointsHarmonizer.canHarmonizeBatches(batches);
        assertNotNull(result, "Result list should not be null for empty input");
        assertTrue(result.isEmpty(), "Empty input should yield empty result list");
    }

    @Test
    void test_canHarmonizeBatches_varied_batches_with_boundaries() {
        List<List<Integer>> batches = Arrays.asList(
                Arrays.asList(2, 4, 8, 6),
                Arrays.asList(2_147_483_620, 2_147_483_640),
                Arrays.asList(1_000_001, 1_000_021, 1_000_041),
                Arrays.asList(7, 7, 7),
                Arrays.asList(6, 10)
        );

        List<Boolean> expected = Arrays.asList(false, false, true, true, false);
        List<Boolean> actual = LoyaltyPointsHarmonizer.canHarmonizeBatches(batches);

        assertNotNull(actual, "Result list should not be null");
        assertEquals(expected.size(), actual.size(), "Result list size should match input batch count");
        assertEquals(expected, actual, "Per-batch results should match expected outcomes in order");
    }


    @Test
    void test_canHarmonizeBatch_empty_inner_batch() {
        List<Integer> empty = new ArrayList<>();
        assertTrue(LoyaltyPointsHarmonizer.canHarmonizeBatch(empty),
                "An empty inner batch should be considered harmonized (true)");
    }


    @Test
    void test_applyDigitBoost_integer_max_overflow_rejected() {
        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.applyDigitBoost(Integer.MAX_VALUE),
                "Integer.MAX_VALUE + lastDigit would overflow; expect rejection");
    }


    @Test
    void test_canHarmonizeBatch_all_negative_batch_rejected() {
        List<Integer> allNegative = Arrays.asList(-1, -5, -100);
        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatch(allNegative),
                "Batch with all negative balances should be rejected");
    }


    @Test
    void test_canHarmonizeBatch_mixed_null_and_negative_elements_rejected() {
        List<Integer> mixed = Arrays.asList(null, -1);
        assertThrows(IllegalArgumentException.class,
                () -> LoyaltyPointsHarmonizer.canHarmonizeBatch(mixed),
                "Batch containing both null and negative elements should be rejected");
    }


    @Test
    void test_applyDigitBoost_zero_multiple_steps_stays_zero() {
        int v = 0;
        for (int i = 0; i < 10; i++) {
            v = LoyaltyPointsHarmonizer.applyDigitBoost(v);
            assertEquals(0, v, "Repeated digit boosts from 0 should remain 0");
        }
    }

    @Test
    void test_canHarmonizeBatches_inputs_not_mutated() {
        List<Integer> inner1 = new ArrayList<>(Arrays.asList(10, 5));
        List<Integer> inner2 = new ArrayList<>(Arrays.asList(7, 27, 47));
        List<List<Integer>> batches = new ArrayList<>();
        batches.add(inner1);
        batches.add(inner2);

        List<List<Integer>> snapshot = new ArrayList<>();
        snapshot.add(new ArrayList<>(inner1));
        snapshot.add(new ArrayList<>(inner2));

        List<Boolean> result = LoyaltyPointsHarmonizer.canHarmonizeBatches(batches);
        assertEquals(Arrays.asList(true, true), result, "Expected results for provided batches");
        assertEquals(snapshot.get(0), batches.get(0), "First inner list should not be mutated");
        assertEquals(snapshot.get(1), batches.get(1), "Second inner list should not be mutated");
    }


    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(LoyaltyPointsHarmonizerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}