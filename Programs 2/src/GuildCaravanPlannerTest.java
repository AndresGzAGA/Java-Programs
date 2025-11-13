import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class GuildCaravanPlannerTest {

    /* -------------------------------------------------------------
       Helper logic used only inside the test suite to compute the
       mathematically minimal cost independently from the solution
       under test. The implementation enumerates all relevant
       capacities and applies a greedy pairing to count the runs.
       ------------------------------------------------------------- */
    private long expectedMinimumTotalCost(List<Integer> guildSizes) {
        if (guildSizes == null || guildSizes.isEmpty()) {
            return 0L;
        }

        // Defensive copy and basic validation.
        List<Integer> sizes = new ArrayList<>(guildSizes);
        for (Integer s : sizes) {
            if (s == null || s < 0) {
                throw new IllegalArgumentException("Illegal guild size: " + s);
            }
        }

        // Candidate capacities: every single guild size and every sum of two distinct guild sizes.
        Set<Integer> candidateCaps = new HashSet<>(sizes);
        int n = sizes.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long sum = (long) sizes.get(i) + sizes.get(j);
                if (sum <= Integer.MAX_VALUE) {
                    candidateCaps.add((int) sum);
                }
            }
        }

        // Ensure the plateau boundary (sum of the two largest guilds) is included.
        Collections.sort(sizes);
        int largest = sizes.get(sizes.size() - 1);
        int secondLargest = sizes.size() > 1 ? sizes.get(sizes.size() - 2) : 0;
        int upperCap = largest + secondLargest;
        if (upperCap < 0) {          // Overflow guard (should never happen with int inputs).
            upperCap = Integer.MAX_VALUE;
        }
        candidateCaps.add(upperCap);

        long best = Long.MAX_VALUE;
        for (int cap : candidateCaps) {
            if (cap < largest) {     // Capacity must accommodate the largest guild.
                continue;
            }
            int runs = calculateRuns(sizes, cap);
            best = Math.min(best, (long) cap * runs);
        }
        return best;
    }

    private int calculateRuns(List<Integer> sortedSizes, int capacity) {
        int i = 0;
        int j = sortedSizes.size() - 1;
        int runs = 0;
        while (i <= j) {
            if (i == j) {            // One guild remains.
                runs++;
                break;
            }
            if (sortedSizes.get(i) + sortedSizes.get(j) <= capacity) {
                i++;                 // Pair smallest with largest when possible.
            }
            j--;
            runs++;
        }
        return runs;
    }

    /* -------------------------------------------------------------
       Core correctness tests for a wide variety of input scenarios.
       ------------------------------------------------------------- */

    @Test
    void testSingleGuildCostEqualsSize() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(5);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(5L, actual);
    }

    @Test
    void testTwoGuildsBetterCombinedThanSeparate() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(3, 4);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(7L, actual);
    }

    @Test
    void testEqualSizedGuildsPreferSmallerCapacity() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(2, 2, 2);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(6L, actual);
    }

    @Test
    void testMixedSizesPairingOptimal() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(3, 1, 3, 1);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(8L, actual);
    }

    @Test
    void testCapacityEqualToSumOfTwoLargestGuilds() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(4, 5);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(9L, actual);
    }

    @Test
    void testInputListIsNotMutated() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = new ArrayList<>(List.of(3, 2, 5, 1));
        List<Integer> copy = new ArrayList<>(guilds);

        try {
            planner.getMinimumTotalCost(guilds);
        } catch (Exception ignored) {
        }

        assertEquals(copy, guilds);
    }

    @Test
    void testEmptyGuildListReturnsZero() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = Collections.emptyList();

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(0L, actual);
    }

    @Test
    void testTwoEqualSizedGuildsTieBetweenStrategies() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(3, 3);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(6L, actual);
    }

    @Test
    void testPairingLargestWithSmallestPreferred() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(8, 2, 2);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(16L, actual);
    }

    @Test
    void testSingleGuildOfMaximumIntegerSize() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(Integer.MAX_VALUE);

        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals((long) Integer.MAX_VALUE, actual);
    }

    @Test
    void testLargeNumberOfSingleMemberGuilds() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = Collections.nCopies(50, 1);

        long expected = 50L;             // 50 runs at capacity 1
        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(expected, actual);
    }

    @Test
    void testMixtureOfLargeAndSmallGuildsEdgeCapacity() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(1000, 999, 1);

        long expected = expectedMinimumTotalCost(guilds);
        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(expected, actual);
    }

    @Test
    void testAscendingGuildSizesOneToHundred() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            guilds.add(i);
        }

        long expected = expectedMinimumTotalCost(guilds);
        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
       Additional edge-case and stress tests.
       ------------------------------------------------------------- */

    @Test
    void testHighCapacityBetterDespiteFewRuns() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(9, 9, 9);

        long actual = planner.getMinimumTotalCost(guilds);

        // Possible strategies:
        //  - Capacity 9, three runs  => cost 27  (optimal)
        //  - Capacity 18, two runs   => cost 36
        //  - Capacity 27, two runs   => cost 54
        assertEquals(27L, actual);
    }

    @Test
    void testUnsortedInputHandledCorrectly() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(5, 1, 4, 3, 2); // deliberately unsorted

        long expected = expectedMinimumTotalCost(guilds);
        long actual = planner.getMinimumTotalCost(guilds);

        assertEquals(expected, actual);
    }

    @Test
    void testCostMayExceedIntRangeButFitsInLong() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        int big = 1_500_000_000; // 1.5B, within int range
        List<Integer> guilds = List.of(big, big);

        long actual = planner.getMinimumTotalCost(guilds);

        // Two equal guilds travelling separately: capacity big, two runs.
        long expected = 2L * big;
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
       Null input validation tests.
       ------------------------------------------------------------- */

    @Test
    void testNullInputListThrowsException() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();

        assertThrows(IllegalArgumentException.class, () -> {
            planner.getMinimumTotalCost(null);
        });
    }

    @Test
    void testListWithNullElementThrowsException() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = Arrays.asList(5, null, 3);

        assertThrows(IllegalArgumentException.class, () -> {
            planner.getMinimumTotalCost(guilds);
        });
    }

    @Test
    void testListWithMultipleNullElementsThrowsException() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = Arrays.asList(null, null, null);

        assertThrows(IllegalArgumentException.class, () -> {
            planner.getMinimumTotalCost(guilds);
        });
    }

    /* -------------------------------------------------------------
       Invalid input validation tests.
       ------------------------------------------------------------- */

    @Test
    void testNegativeGuildSizeThrowsException() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(5, -1, 3);

        assertThrows(IllegalArgumentException.class, () -> {
            planner.getMinimumTotalCost(guilds);
        });
    }

    @Test
    void testSingleNegativeGuildSizeThrowsException() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(-10);

        assertThrows(IllegalArgumentException.class, () -> {
            planner.getMinimumTotalCost(guilds);
        });
    }

    @Test
    void testZeroGuildSizeIsValid() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = List.of(0, 5, 3);

        long actual = planner.getMinimumTotalCost(guilds);
        long expected = expectedMinimumTotalCost(guilds);

        assertEquals(expected, actual);
    }

    @Test
    void testMixedValidAndInvalidInputThrowsException() {
        GuildCaravanPlanner planner = new GuildCaravanPlanner();
        List<Integer> guilds = Arrays.asList(5, null, -2, 10);

        assertThrows(IllegalArgumentException.class, () -> {
            planner.getMinimumTotalCost(guilds);
        });
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(GuildCaravanPlannerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}