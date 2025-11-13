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

public class HospitalDepartmentPlannerTest {

    private final HospitalDepartmentPlanner planner = new HospitalDepartmentPlanner();

    @Test
    @DisplayName("Single department requires no closures regardless of overflow")
    void testSingleDepartmentNoClosures() {
        List<Integer> expected = Arrays.asList(0);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(100),
                50
        );

        assertIterableEquals(
                expected,
                actual,
                "With only one department open, it is already the busiest and should require zero closures."
        );
    }

    @Test
    @DisplayName("Two-department hospital – simple dominance shift")
    void testTwoDepartmentsSimple() {
        List<Integer> expected = Arrays.asList(0, 1);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(10, 5),
                0
        );

        assertIterableEquals(
                expected,
                actual,
                "Department 0 is already dominant; department 1 must close department 0 to gain dominance."
        );
    }

    @Test
    @DisplayName("Initial overflow allocation impacts required closures")
    void testInitialOverflow() {
        List<Integer> expected = Arrays.asList(0, 1, 2);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(5, 5, 5),
                5
        );

        assertIterableEquals(
                expected,
                actual,
                "After the initial overflow is assigned to department 0, departments 1 and 2 must close 1 and 2 other departments respectively."
        );
    }

    @Test
    @DisplayName("Initial leader is the last department")
    void testLargestDepartmentLast() {
        List<Integer> expected = Arrays.asList(1, 2, 0);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(3, 2, 7),
                0
        );

        assertIterableEquals(
                expected,
                actual,
                "Departments 0 and 1 each need closures to surpass department 2, which is initially dominant."
        );
    }

    @Test
    @DisplayName("Mixed case with four departments and initial overflow")
    void testMixedLargerScenario() {
        List<Integer> expected = Arrays.asList(1, 2, 0, 3);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(3, 1, 9, 2),
                4
        );

        assertIterableEquals(
                expected,
                actual,
                "Complex scenario: verify calculated closures for each department match the analytically derived expectations."
        );
    }

    @Test
    @DisplayName("Cascading dominance where a tail department is initially largest")
    void testCascadingDominanceWithTailDepartment() {
        List<Integer> expected = Arrays.asList(1, 1, 2, 0);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(7, 7, 7, 14),
                0
        );

        assertIterableEquals(
                expected,
                actual,
                "Departments 0 and 1 each need one closure; department 2 needs two, while department 3 is already dominant."
        );
    }

    @Test
    @DisplayName("Massive overflow strongly favors first department and increases others' closure counts")
    void testMassiveOverflowScenario() {
        List<Integer> expected = Arrays.asList(0, 1, 2);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(1, 2, 3),
                100
        );

        assertIterableEquals(
                expected,
                actual,
                "Large overflow gives department 0 a commanding lead; departments 1 and 2 require one and two closures respectively."
        );
    }

    @Test
    @DisplayName("Mixed department sizes with overflow create specific closure patterns")
    void testMixedDepartmentSizesWithOverflow() {
        List<Integer> expected = Arrays.asList(1, 0, 2, 3, 4);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(5, 20, 15, 4, 10),
                6
        );

        assertIterableEquals(
                expected,
                actual,
                "Verify that each subsequent department needs an additional closure to become dominant in this mixed scenario."
        );
    }

    @Test
    @DisplayName("No departments yields an empty result list")
    void testNoDepartments() {
        List<Integer> actual = planner.calculateMinimumClosures(Collections.emptyList(), 10);
        assertTrue(actual.isEmpty(), "With no departments open, the planner should return an empty list.");
    }

    @Test
    @DisplayName("Multiple invocations yield consistent, stateless results")
    void testRepeatedCallsConsistency() {
        List<Integer> input = Arrays.asList(8, 3, 1);
        int overflow = 2;
        List<Integer> expected = Arrays.asList(0, 1, 2);

        List<Integer> firstCall = planner.calculateMinimumClosures(input, overflow);
        List<Integer> secondCall = planner.calculateMinimumClosures(input, overflow);

        assertIterableEquals(expected, firstCall, "First call should return the expected dominance closures.");
        assertIterableEquals(expected, secondCall, "Second call should return identical results, proving stateless behavior.");
    }

    @Test
    @DisplayName("Two departments with equal patients require closure of the first to give dominance to second")
    void testTwoDepartmentsEqualPatients() {
        List<Integer> expected = Arrays.asList(0, 1);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(5, 5),
                0
        );

        assertIterableEquals(
                expected,
                actual,
                "With equal patient counts, department 0 is dominant by tie-break; department 1 must close department 0 to become dominant."
        );
    }

    @Test
    @DisplayName("Null department list should throw IllegalArgumentException")
    void testNullDepartmentList() {
        assertThrows(IllegalArgumentException.class, () -> {
            planner.calculateMinimumClosures(null, 5);
        });
    }

    @Test
    @DisplayName("Negative overflow should throw IllegalArgumentException")
    void testNegativeOverflow() {
        assertThrows(IllegalArgumentException.class, () -> {
            planner.calculateMinimumClosures(Arrays.asList(1, 2, 3), -1);
        });
    }

    @Test
    @DisplayName("Negative department patients should throw IllegalArgumentException")
    void testNegativeDepartmentPatients() {
        assertThrows(IllegalArgumentException.class, () -> {
            planner.calculateMinimumClosures(Arrays.asList(1, -2, 3), 5);
        });
    }

    @Test
    @DisplayName("Values that would cause overflow should throw ArithmeticException")
    void testOverflowPrevention() {
        assertThrows(ArithmeticException.class, () -> {
            planner.calculateMinimumClosures(
                    Arrays.asList(Integer.MAX_VALUE, Integer.MAX_VALUE - 1, Integer.MAX_VALUE - 2),
                    Integer.MAX_VALUE
            );
        }, "Should throw ArithmeticException when integer overflow would occur");
    }

    @Test
    @DisplayName("Large but safe values should work correctly")
    void testLargeSafeValues() {
        List<Integer> expected = Arrays.asList(0, 1, 2);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(1000000, 999999, 999998),
                1000000
        );

        assertIterableEquals(
                expected,
                actual,
                "Large but safe values should work without overflow"
        );
    }

    @Test
    @DisplayName("Department with fewest patients requires most closures")
    void testSmallestDepartmentNeedsMostClosures() {
        List<Integer> expected = Arrays.asList(1, 2, 0);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(1, 5, 10),
                0
        );

        assertIterableEquals(
                expected,
                actual,
                "Department 0 needs 1 closure, dept 1 needs 2 closures, dept 2 is already dominant"
        );
    }

    @Test
    @DisplayName("Three departments with varied patient counts")
    void testThreeDepartmentsVaried() {
        List<Integer> expected = Arrays.asList(0, 1, 2);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(15, 3, 8),
                0
        );

        assertIterableEquals(
                expected,
                actual,
                "Department 0 is already dominant, dept 1 needs 1 closure, dept 2 needs 2 closures"
        );
    }

    @Test
    @DisplayName("Five departments ascending order")
    void testFiveDepartmentsAscending() {
        List<Integer> expected = Arrays.asList(1, 2, 2, 3, 0);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(1, 2, 3, 4, 5),
                0
        );

        assertIterableEquals(
                expected,
                actual,
                "Each department needs different closure counts to become dominant"
        );
    }

    @Test
    @DisplayName("Complex scenario with strategic closures")
    void testStrategicClosures() {
        List<Integer> expected = Arrays.asList(1, 1, 0, 3);

        List<Integer> actual = planner.calculateMinimumClosures(
                Arrays.asList(10, 20, 30, 25),
                5
        );

        assertIterableEquals(
                expected,
                actual,
                "Department 2 is dominant, dept 3 needs 3 closures to become dominant"
        );
    }

    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(HospitalDepartmentPlannerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}