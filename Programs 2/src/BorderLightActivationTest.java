import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class BorderLightActivationTest {

    @Test
    public void testNegative_h() {
        assertFalse(
                BorderLightActivation.canActivateBorders(-1, 3, 1, 1, 1, 1),
                "Failed for input (-1,3,1,1,1,1): expected false but got true."
        );
    }

    @Test
    public void testNegative_w() {
        assertFalse(
                BorderLightActivation.canActivateBorders(3, -1, 1, 1, 1, 1),
                "Failed for input (3,-1,1,1,1,1): expected false but got true."
        );
    }

    @Test
    public void testNegative_U() {
        assertFalse(
                BorderLightActivation.canActivateBorders(3, 3, -1, 1, 1, 1),
                "Failed for input (3,3,-1,1,1,1): expected false but got true."
        );
    }

    @Test
    public void testNegative_R() {
        assertFalse(
                BorderLightActivation.canActivateBorders(3, 3, 1, -1, 1, 1),
                "Failed for input (3,3,1,-1,1,1): expected false but got true."
        );
    }

    @Test
    public void testNegative_D() {
        assertFalse(
                BorderLightActivation.canActivateBorders(3, 3, 1, 1, -1, 1),
                "Failed for input (3,3,1,1,-1,1): expected false but got true."
        );
    }

    @Test
    public void testNegative_L() {
        assertFalse(
                BorderLightActivation.canActivateBorders(3, 3, 1, 1, 1, -1),
                "Failed for input (3,3,1,1,1,-1): expected false but got true."
        );
    }

    @Test
    public void testExampleCaseYES1() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 3, 1, 2, 1, 2),
                "Failed for input (3,3,1,2,1,2): expected true but got false."
        );
    }

    @Test
    public void testExampleCaseYES2() {
        assertTrue(
                BorderLightActivation.canActivateBorders(5, 2, 1, 1, 1, 1),
                "Failed for input (5,2,1,1,1,1): expected true but got false."
        );
    }

    @Test
    public void testExampleCaseNO() {
        assertFalse(
                BorderLightActivation.canActivateBorders(4, 4, 3, 0, 3, 0),
                "Failed for input (4,4,3,0,3,0): expected false but got true."
        );
    }

    // Minimal grid tests
    @Test
    public void testMinimalGridAllOff() {
        assertTrue(
                BorderLightActivation.canActivateBorders(2, 2, 0, 0, 0, 0),
                "Failed for input (2,2,0,0,0,0): expected true but got false."
        );
    }

    @Test
    public void testMinimalGridAllOn() {
        assertTrue(
                BorderLightActivation.canActivateBorders(2, 2, 2, 2, 2, 2),
                "Failed for input (2,2,2,2,2,2): expected true but got false."
        );
    }

    @Test
    public void testMinimalGridImpossibleSideMismatch() {
        assertFalse(
                BorderLightActivation.canActivateBorders(2, 2, 1, 0, 1, 0),
                "Failed for input (2,2,1,0,1,0): expected false but got true."
        );
    }

    // Small grid tests
    @Test
    public void testSmallGridBalanced() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 3, 2, 2, 2, 2),
                "Failed for input (3,3,2,2,2,2): expected true but got false."
        );
    }

    @Test
    public void testSmallGridImpossibleConflictingCorners() {
        assertFalse(
                BorderLightActivation.canActivateBorders(3, 3, 0, 3, 0, 3),
                "Failed for input (3,3,0,3,0,3): expected false but got true."
        );
    }

    @Test
    public void testSmallGridOneCornerNeededPerEnd() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 4, 3, 3, 3, 1),
                "Failed for input (3,4,3,3,3,1): expected true but got false."
        );
    }

    @Test
    public void testSmallGridFull3x3() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 3, 3, 3, 3, 3),
                "Failed for input (3,3,3,3,3,3): expected true but got false."
        );
    }

    // Mid grid tests
    @Test
    public void testMidGridNoCornerNeeded() {
        assertTrue(
                BorderLightActivation.canActivateBorders(4, 4, 1, 2, 1, 2),
                "Failed for input (4,4,1,2,1,2): expected true but got false."
        );
    }

    @Test
    public void testMidGridFullActivation() {
        assertTrue(
                BorderLightActivation.canActivateBorders(4, 4, 4, 4, 4, 4),
                "Failed for input (4,4,4,4,4,4): expected true but got false."
        );
    }

    // Large grid tests
    @Test
    public void testLargeGridAllMax() {
        assertTrue(
                BorderLightActivation.canActivateBorders(50, 50, 50, 50, 50, 50),
                "Failed for input (50,50,50,50,50,50): expected true but got false."
        );
    }

    @Test
    public void testLargeGridOneLessThanMax() {
        assertTrue(
                BorderLightActivation.canActivateBorders(50, 50, 49, 49, 49, 49),
                "Failed for input (50,50,49,49,49,49): expected true but got false."
        );
    }

    @Test
    public void testLargeGridImpossibleAdjacent() {
        assertFalse(
                BorderLightActivation.canActivateBorders(10, 10, 0, 9, 0, 9),
                "Failed for input (10,10,0,9,0,9): expected false but got true."
        );
    }

    @Test
    public void testInvalidRequirementExceedsWidth() {
        assertFalse(
                BorderLightActivation.canActivateBorders(5, 5, 6, 0, 0, 0),
                "Failed for input (5,5,6,0,0,0): expected false but got true."
        );
    }

    @Test
    public void testInvalidRequirementExceedsHeightR() {
        assertFalse(
                BorderLightActivation.canActivateBorders(5, 5, 1, 6, 1, 1),
                "Failed for input (5,5,1,6,1,1): expected false but got true."
        );
    }

    @Test
    public void testInvalidRequirementExceedsWidthD() {
        assertFalse(
                BorderLightActivation.canActivateBorders(5, 5, 1, 1, 6, 1),
                "Failed for input (5,5,1,1,6,1): expected false but got true."
        );
    }

    @Test
    public void testInvalidRequirementExceedsHeightL() {
        assertFalse(
                BorderLightActivation.canActivateBorders(5, 5, 1, 1, 1, 6),
                "Failed for input (5,5,1,1,1,6): expected false but got true."
        );
    }

    // Wide grid tests
    @Test
    public void testSmallGrid2x3FullBorders() {
        assertTrue(
                BorderLightActivation.canActivateBorders(2, 3, 3, 2, 3, 2),
                "Failed for input (2,3,3,2,3,2): expected true but got false."
        );
    }

    @Test
    public void testSmallGrid3x2FullBorders() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 2, 2, 3, 2, 3),
                "Failed for input (3,2,2,3,2,3): expected true but got false."
        );
    }

    @Test
    public void testSmallGrid3x2ImpossibleCornerOnly() {
        assertFalse(
                BorderLightActivation.canActivateBorders(3, 2, 0, 3, 0, 3),
                "Failed for input (3,2,0,3,0,3): expected false but got true."
        );
    }

    @Test
    public void testSmallGrid3x2Balanced() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 2, 2, 2, 2, 2),
                "Failed for input (3,2,2,2,2,2): expected true but got false."
        );
    }

    @Test
    public void testWideGrid2x100FullBorders() {
        assertTrue(
                BorderLightActivation.canActivateBorders(2, 100, 100, 2, 100, 2),
                "Failed for input (2,100,100,2,100,2): expected true but got false."
        );
    }

    @Test
    public void testWideGrid2x100ImpossibleSingleCorner() {
        assertFalse(
                BorderLightActivation.canActivateBorders(2, 100, 100, 1, 100, 1),
                "Failed for input (2,100,100,1,100,1): expected false but got true."
        );
    }

    // Square grid tests
    @Test
    public void testSquareGrid5x5CornerMixTrue() {
        assertTrue(
                BorderLightActivation.canActivateBorders(5, 5, 4, 2, 4, 0),
                "Failed for input (5,5,4,2,4,0): expected true but got false."
        );
    }

    @Test
    public void testSquareGrid5x5OppositeFullSidesTrue() {
        assertTrue(
                BorderLightActivation.canActivateBorders(5, 5, 2, 5, 2, 5),
                "Failed for input (5,5,2,5,2,5): expected true but got false."
        );
    }

    @Test
    public void testLargeGrid100x100NearlyFullTrue() {
        assertTrue(
                BorderLightActivation.canActivateBorders(100, 100, 98, 98, 98, 98),
                "Failed for input (100,100,98,98,98,98): expected true but got false."
        );
    }

    @Test
    public void testSquareGrid5x5OppositeFullSidesFalse() {
        assertFalse(
                BorderLightActivation.canActivateBorders(5, 5, 0, 5, 0, 5),
                "Failed for input (5,5,0,5,0,5): expected false but got true."
        );
    }

    @Test
    public void testSquareGrid3x3AllSidesOne() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 3, 1, 1, 1, 1),
                "Failed for input (3,3,1,1,1,1): expected true but got false."
        );
    }

    @Test
    public void testSquareGrid3x3LeftHeavyTrue() {
        assertTrue(
                BorderLightActivation.canActivateBorders(3, 3, 1, 1, 1, 2),
                "Failed for input (3,3,1,1,1,2): expected true but got false."
        );
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(BorderLightActivationTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}