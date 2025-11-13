import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class DayTradingMarginSimulatorTest {

    private static final double EPS = 1e-12; // tolerance for floating-point comparison

    @Test
    @DisplayName("Illustrative example: starting margin 1, two trades, target 1 → probability 1")
    void testIllustrativeExampleProbabilityOne() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                // Always profitable, credits 1 unit immediately
                new DayTradingMarginSimulator.Trade(1.0, true, 1),
                // 50 % profitable, remains open until settlement
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );

        double actual = simulator.estimateProbability(1, trades, 1);
        assertEquals(1.0, actual, EPS,
                "Probability mismatch for the illustrative example (expected 1.0)");
    }

    @Test
    @DisplayName("No trades and target 0 should always succeed (probability = 1)")
    void testNoTradesTargetZero() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        double actual = simulator.estimateProbability(3, Collections.emptyList(), 0);
        assertEquals(1.0, actual, EPS,
                "With no trades and a win target of 0, success should be certain");
    }

    @Test
    @DisplayName("No trades but positive target wins is impossible (probability = 0)")
    void testNoTradesPositiveTarget() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        double actual = simulator.estimateProbability(3, Collections.emptyList(), 2);
        assertEquals(0.0, actual, EPS,
                "With no trades available, achieving any positive number of wins is impossible");
    }

    @Test
    @DisplayName("All trades guaranteed to lose cannot achieve positive target wins (probability = 0)")
    void testGuaranteedLosingTrades() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                new DayTradingMarginSimulator.Trade(0.0, true, 0),
                new DayTradingMarginSimulator.Trade(0.0, false, 0),
                new DayTradingMarginSimulator.Trade(0.0, true, 0)
        );

        double actual = simulator.estimateProbability(2, trades, 1);
        assertEquals(0.0, actual, EPS,
                "If every trade is certain to lose, the probability of ≥1 win must be 0");
    }

    @Test
    @DisplayName("Margin breach makes 2-win target unattainable with starting margin 1 (probability = 0)")
    void testMarginBreachImpossible() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                new DayTradingMarginSimulator.Trade(0.5, false, 0),
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );

        double actual = simulator.estimateProbability(1, trades, 2);
        assertEquals(0.0, actual, EPS,
                "Two simultaneous open-until-settlement wins require ≥2 free units; starting margin 1 can never comply");
    }

    @Test
    @DisplayName("Capacity exactly equals potential locked units: probability should equal chance both trades win (0.25)")
    void testMarginEdgeExactCapacity() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                new DayTradingMarginSimulator.Trade(0.5, false, 0),
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );

        double actual = simulator.estimateProbability(2, trades, 2);
        assertEquals(0.25, actual, EPS,
                "With starting margin 2, exactly two wins keep margin at capacity; probability = 0.5 × 0.5 = 0.25");
    }

    @Test
    @DisplayName("Immediate credit increases capacity, boosting overall success probability to 0.75")
    void testImmediateCreditBoostsCapacity() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                // May immediately credit 1 extra unit
                new DayTradingMarginSimulator.Trade(0.5, true, 1),
                // May remain open, locking 1 unit
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );

        double actual = simulator.estimateProbability(1, trades, 1);
        assertEquals(0.75, actual, EPS,
                "Incorrect probability when the first trade can enlarge the free-margin pool");
    }

    @Test
    @DisplayName("Unlimited margin reduces problem to pure binomial probability: 5 trades, target 4 wins → 0.1875")
    void testUnlimitedMarginBinomialReduction() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                new DayTradingMarginSimulator.Trade(0.5, false, 0),
                new DayTradingMarginSimulator.Trade(0.5, false, 0),
                new DayTradingMarginSimulator.Trade(0.5, false, 0),
                new DayTradingMarginSimulator.Trade(0.5, false, 0),
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );

        double actual = simulator.estimateProbability(10, trades, 4);
        assertEquals(0.1875, actual, EPS,
                "Probability for ≥4 wins out of 5 fair trades should be 3/16 = 0.1875");
    }

    @Test
    @DisplayName("Starting margin 0 makes any non-empty trading schedule impossible (probability = 0)")
    void testZeroStartingMarginAlwaysFails() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades =
                Collections.singletonList(new DayTradingMarginSimulator.Trade(1.0, true, 2)); // even certain profit

        double actual = simulator.estimateProbability(0, trades, 1);
        assertEquals(0.0, actual, EPS,
                "With zero starting margin, no trade can be placed, so success is impossible");
    }

    @Test
    @DisplayName("Large guaranteed immediate credit enables multiple open wins – overall success probability 1")
    void testGuaranteedImmediateCreditEnsuresSuccess() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                // Always wins, immediately credits 2 extra units (capacity rises to 3)
                new DayTradingMarginSimulator.Trade(1.0, true, 2),
                // Two wins that remain open, each locking 1 unit
                new DayTradingMarginSimulator.Trade(1.0, false, 0),
                new DayTradingMarginSimulator.Trade(1.0, false, 0)
        );

        double actual = simulator.estimateProbability(1, trades, 3);
        assertEquals(1.0, actual, EPS,
                "With an assured early credit expanding capacity, margin compliance and target attainment are certain");
    }

    @Test
    @DisplayName("Mixed immediate-credit and open trades: computed success probability 0.625")
    void testMixedImmediateAndOpenProbability() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                // 25 % chance to instantly credit 2 units (and count as a win)
                new DayTradingMarginSimulator.Trade(0.25, true, 2),
                // 50 % chance to win but remains open until settlement
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );

        double actual = simulator.estimateProbability(1, trades, 1);
        assertEquals(0.625, actual, EPS,
                "Probability should be 0.25 (first trade wins) + 0.75×0.5 (first loses, second wins) = 0.625");
    }

    // --------------------------- Additional edge-case and critical-path tests ---------------------------

    @Test
    @DisplayName("Target exceeds number of trades: probability must be 0")
    void testTargetExceedsAvailableTrades() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                new DayTradingMarginSimulator.Trade(0.9, false, 0),
                new DayTradingMarginSimulator.Trade(0.9, false, 0)
        );

        double actual = simulator.estimateProbability(5, trades, 3);
        assertEquals(0.0, actual, EPS,
                "Cannot achieve 3 wins with only 2 trades in the schedule");
    }

    @Test
    @DisplayName("Immediate credit then two open trades: success probability 0.375")
    void testImmediateCreditFollowedByOpenTrades() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();

        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                // 50 % chance to win and credit 2 extra margin units immediately
                new DayTradingMarginSimulator.Trade(0.5, true, 2),
                // Two trades that remain open until settlement, each 50 % chance to win
                new DayTradingMarginSimulator.Trade(0.5, false, 0),
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );

        double actual = simulator.estimateProbability(1, trades, 2);
        assertEquals(0.375, actual, EPS,
                "Success requires the first trade to win (0.5) and at least one of the remaining two to win (0.75): 0.5×0.75 = 0.375");
    }

    @Test
    @DisplayName("Null trade list should throw NullPointerException")
    void testNullTradesListThrows() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();
        assertThrows(NullPointerException.class,
                () -> simulator.estimateProbability(1, null, 0),
                "Passing a null trade list should result in NullPointerException");
    }

    @Test
    @DisplayName("Null trade in trade list should throw NullPointerException")
    void testNullTradeElementThrows() {
        DayTradingMarginSimulator simulator = new DayTradingMarginSimulator();
        List<DayTradingMarginSimulator.Trade> trades = Arrays.asList(
                null,
                new DayTradingMarginSimulator.Trade(0.5, false, 0)
        );
        assertThrows(NullPointerException.class,
                () -> simulator.estimateProbability(1, trades, 0),
                "Passing a null trade element should result in NullPointerException");
    }

    @Test
    @DisplayName("Impossible probability should throw illegal argument exception")
    void testNegativeProbabilityThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new DayTradingMarginSimulator.Trade(-0.1, false, 0),
                "Passing a negative probability should result in IllegalArgumentException");

        assertThrows(IllegalArgumentException.class,
                () -> new DayTradingMarginSimulator.Trade(1.1, false, 0),
                "Passing a probability greater than 1 should result in IllegalArgumentException");
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(DayTradingMarginSimulatorTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}