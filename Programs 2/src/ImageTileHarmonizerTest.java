import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class ImageTileHarmonizerTest {

    @Test
    public void testHarmonize_3x5_ShouldReturn2And1() {
        assertArrayEquals(new long[]{2L,1L}, ImageTileHarmonizer.harmonize(3L,5L));
    }

    @Test
    public void testHarmonize_4x4_ShouldReturn4And0() {
        assertArrayEquals(new long[]{4L,0L}, ImageTileHarmonizer.harmonize(4L,4L));
    }

    @Test
    public void testHarmonize_0x5_ShouldReturn5And0() {
        assertArrayEquals(new long[]{5L,0L}, ImageTileHarmonizer.harmonize(0L,5L));
    }

    @Test
    public void testHarmonize_9x15_ShouldReturn6And3() {
        assertArrayEquals(new long[]{6L,3L}, ImageTileHarmonizer.harmonize(9L,15L));
    }

    @Test
    public void testHarmonize_8x9_ShouldReturn1And0() {
        assertArrayEquals(new long[]{1L,0L}, ImageTileHarmonizer.harmonize(8L,9L));
    }

    @Test
    public void testHarmonize_0x0_ShouldReturn0And0() {
        assertArrayEquals(new long[]{0L,0L}, ImageTileHarmonizer.harmonize(0L,0L));
    }

    @Test
    public void testHarmonize_SingleDimensionZero_ShouldReturnDimensionAnd0() {
        assertArrayEquals(new long[]{7L,0L}, ImageTileHarmonizer.harmonize(0L,7L));
        assertArrayEquals(new long[]{8L,0L}, ImageTileHarmonizer.harmonize(8L,0L));
    }

    @Test
    public void testHarmonize_10x14_ShouldReturn4And2() {
        assertArrayEquals(new long[]{4L,2L}, ImageTileHarmonizer.harmonize(10L,14L));
    }

    @Test
    public void testHarmonize_15x21_ShouldReturn6And3() {
        assertArrayEquals(new long[]{6L,3L}, ImageTileHarmonizer.harmonize(15L,21L));
    }

    @Test
    public void testHarmonize_PadImprovementScenario_3x7_ShouldReturn4And1() {
        assertArrayEquals(new long[]{4L,1L}, ImageTileHarmonizer.harmonize(3L,7L));
    }

    @Test
    public void testHarmonize_CropImprovementScenario_10x13_ShouldReturn3And1() {
        assertArrayEquals(new long[]{3L,1L}, ImageTileHarmonizer.harmonize(10L,13L));
    }

    @Test
    public void testHarmonize_CropImprovementScenario_6x11_ShouldReturn5And1() {
        assertArrayEquals(new long[]{5L,1L}, ImageTileHarmonizer.harmonize(6L,11L));
    }

    @Test
    public void testHarmonize_PadImprovementScenario_5x9_ShouldReturn2And1() {
        assertArrayEquals(new long[]{2L,1L}, ImageTileHarmonizer.harmonize(5L,9L));
    }

    @Test
    public void testHarmonize_PadImprovementScenario_14x17_ShouldReturn3And1() {
        assertArrayEquals(new long[]{3L,1L}, ImageTileHarmonizer.harmonize(14L,17L));
    }

    @Test
    public void testHarmonize_PadAndCropEqualImprovement_17x7_ShouldReturn2And1() {
        assertArrayEquals(new long[]{2L,1L}, ImageTileHarmonizer.harmonize(17L,7L));
    }

    @Test
    public void testHarmonize_CropImprovementWithOneDimensionOne_1x100_ShouldReturn99And1() {
        assertArrayEquals(new long[]{99L,1L}, ImageTileHarmonizer.harmonize(1L,100L));
    }

    @Test
    public void testHarmonize_CropImprovementWithOneDimensionOne_100x1_ShouldReturn99And1() {
        assertArrayEquals(new long[]{99L,1L}, ImageTileHarmonizer.harmonize(100L,1L));
    }

    @Test
    public void testHarmonize_LargeCropImprovementScenario_BigAndOne() {
        long big = 1_000_000_000_000_000_000L;
        assertArrayEquals(new long[]{big-1,1L}, ImageTileHarmonizer.harmonize(big,1L));
    }

    @Test
    public void testHarmonize_LargePadImprovementScenario_BigMinusThreeAndBigMinusOne() {
        long big = 1_000_000_000_000_000_000L;
        assertArrayEquals(new long[]{2L,1L}, ImageTileHarmonizer.harmonize(big-3,big-1));
    }

    @Test
    public void testHarmonize_1x1_ShouldReturn1And0() {
        assertArrayEquals(new long[]{1L,0L}, ImageTileHarmonizer.harmonize(1L,1L));
    }

    @Test
    public void testHarmonize_LargeDimensions() {
        long big = 1_000_000_000_000_000_000L;
        assertArrayEquals(new long[]{big,0L}, ImageTileHarmonizer.harmonize(big,big));
        assertArrayEquals(new long[]{big,0L}, ImageTileHarmonizer.harmonize(big,0L));
        assertArrayEquals(new long[]{1L,0L}, ImageTileHarmonizer.harmonize(big-1,big));
    }

    // original symmetric loop test (keeps for coverage)
    @Test
    public void testHarmonize_SymmetricInputs() {
        long[][] pairs = {{6L,11L},{10L,13L},{12L,5L},{5L,9L}};
        for (long[] p : pairs) {
            long[] r1 = ImageTileHarmonizer.harmonize(p[0],p[1]);
            long[] r2 = ImageTileHarmonizer.harmonize(p[1],p[0]);
            assertArrayEquals(r1,r2);
        }
    }

    @Test
    public void testHarmonize_MultiStepPadScenario_4x10_ShouldReturn6And2() {
        assertArrayEquals(new long[]{6L,2L}, ImageTileHarmonizer.harmonize(4L,10L));
    }

    @Test
    public void testHarmonize_MultiStepPadScenario_12x5_ShouldReturn7And2() {
        assertArrayEquals(new long[]{7L,2L}, ImageTileHarmonizer.harmonize(12L,5L));
    }

    // -----------------------------
    // ADDED / MISSING TEST CASES
    // -----------------------------

    // 1) Negative inputs should be rejected (spec-dependent). If your spec wants
    // negatives handled differently, change these to the appropriate assertions.


    @Test
    public void testHarmonize_NegativeHeight_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ImageTileHarmonizer.harmonize(5L, -1L));
    }


    // 2) Very large inputs should not overflow and should return a valid two-element array
    @Test
    public void testHarmonize_LongMaxValues_NoOverflowOrCrash() {
        long a = Long.MAX_VALUE;
        long b = Long.MAX_VALUE - 1;
        long[] res = assertDoesNotThrow(() -> ImageTileHarmonizer.harmonize(a, b));
        assertNotNull(res, "Result must not be null for large inputs");
        assertEquals(2, res.length, "Result array must have exactly two elements");
        // Basic property checks: outputs must be non-negative and not exceed inputs (domain rule)
        assertTrue(res[0] >= 0 && res[1] >= 0, "Result elements must be non-negative");
        assertTrue(res[0] <= Math.max(a,b) && res[1] <= Math.max(a,b), "Result elements must be bounded by inputs");
    }

    // 3) Result properties: steps/flags must be non-negative (second element interpreted as steps/flag)
    @Test
    public void testHarmonize_SecondElementNonNegative() {
        long[] r = ImageTileHarmonizer.harmonize(100L, 250L);
        assertNotNull(r);
        assertEquals(2, r.length);
        assertTrue(r[1] >= 0, "Second element (steps/flag) should be non-negative");
    }

    // 4) Deterministic: repeated calls with same inputs yield identical outputs
    @Test
    public void testHarmonize_RepeatedCallsDeterministic() {
        long[] r1 = ImageTileHarmonizer.harmonize(1234567L, 7654321L);
        long[] r2 = ImageTileHarmonizer.harmonize(1234567L, 7654321L);
        assertArrayEquals(r1, r2, "harmony result must be deterministic for same inputs");
    }



    // 6) Results should be bounded by input magnitudes (sanity/property check)
    @Test
    public void testHarmonize_ResultBounds() {
        long w = 1000L;
        long h = 500L;
        long[] r = ImageTileHarmonizer.harmonize(w, h);
        assertNotNull(r);
        assertEquals(2, r.length);
        assertTrue(r[0] >= 0 && r[0] <= Math.max(w, h), "first element must be within [0, max(input)]");
        assertTrue(r[1] >= 0 && r[1] <= Math.max(w, h), "second element must be within [0, max(input)]");
    }

    @Test
    public void testHarmonize_LongMinValues_NoOverflowOrCrash() {
        long a = Long.MIN_VALUE;
        long b = Long.MIN_VALUE + 1;
        assertDoesNotThrow(() -> ImageTileHarmonizer.harmonize(a, b));
    }

    // Example assuming harmonize returns [optimalValue, minSteps]
    @Test
    public void testHarmonize_MinimumSteps_Example() {
        long[] r = ImageTileHarmonizer.harmonize(10L, 14L);
        assertEquals(4L, r[0]);
        assertEquals(2L, r[1]); // check the minimal steps if that is expected
    }
    @Test
    public void testHarmonize_NegativeWidth_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ImageTileHarmonizer.harmonize(-5L, 10L));
    }
    @Test
    public void testHarmonize_MixedSigns_ShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> ImageTileHarmonizer.harmonize(-5L, 8L));
    }



    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(ImageTileHarmonizerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}
