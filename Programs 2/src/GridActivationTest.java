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

public class GridActivationTest {

    @Test
    public void testSingleCellZero() {
        List<List<String>> input = Collections.singletonList(Collections.singletonList("0"));
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x1 grid with '0' should be reachable");
    }

    @Test
    public void testSingleCellOne() {
        List<List<String>> input = Collections.singletonList(Collections.singletonList("1"));
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x1 grid with '1' (odd count) should be unreachable");
    }

    @Test
    public void testSingleRowTwoOnesAdjacent() {
        List<String> grid = Collections.singletonList("11");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x2 grid '11' adjacency prohibits activation");
    }

    @Test
    public void testSingleRowThreeLengthReachable() {
        List<String> grid = Collections.singletonList("101");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x3 grid '101' should be reachable via one non-adjacent operation");
    }

    @Test
    public void testSingleRowFourOnesEvenReachable() {
        List<String> grid = Collections.singletonList("1111");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x4 grid '1111' should be reachable by two non-adjacent pairings");
    }

    @Test
    public void testTwoByTwoBlockReachable() {
        List<String> grid = Arrays.asList("11", "11");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x2 block of ones should be reachable via two diagonal activations");
    }

    @Test
    public void testTwoByTwoDiagonalReachable() {
        List<String> grid = Arrays.asList("10", "01");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x2 grid with ones at (1,1) and (2,2) should be reachable");
    }

    @Test
    public void testTwoByTwoAdjacentUnreachable() {
        List<String> grid = Arrays.asList("11", "00");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x2 grid with adjacent ones in the same row should be unreachable");
    }

    @Test
    public void testOddNumberOfOnesUnreachable() {
        List<String> grid = Arrays.asList("101", "001");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "Grid with odd number of ones should be unreachable");
    }

    @Test
    public void testCornerFourReachable() {
        List<String> grid = Arrays.asList(
                "101",
                "000",
                "101"
        );
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "3x3 corners pattern should be reachable by non-adjacent pairings");
    }

    @Test
    public void testMultipleConfigurations() {
        List<List<String>> input = Arrays.asList(
                Collections.singletonList("101"),
                Arrays.asList("11", "00"),
                Arrays.asList("10", "01"),
                Arrays.asList("101", "001")
        );
        List<String> expected = Arrays.asList("YES", "NO", "YES", "NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "Mixed configurations should yield [YES, NO, YES, NO] in order");
    }

    @Test
    public void testLargeAllZeroGrid() {
        int size = 50;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            sb.append('0');
        }
        String row = sb.toString();
        List<String> grid = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            grid.add(row);
        }
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "50x50 all-zero grid should be reachable");
    }

    @Test
    public void testSingleColumnTwoOnesAdjacent() {
        List<String> grid = Arrays.asList("1", "1");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x1 grid with adjacent ones vertically should be unreachable");
    }

    @Test
    public void testSingleColumnThreeLengthReachable() {
        List<String> grid = Arrays.asList("1", "0", "1");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "3x1 grid '1','0','1' should be reachable via one non-adjacent operation");
    }

    @Test
    public void testSingleColumnThreeOnesOddUnreachable() {
        List<String> grid = Arrays.asList("1", "1", "1");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "3x1 grid with three ones should be unreachable (odd count)");
    }

    @Test
    public void testSingleColumnFourOnesReachable() {
        List<String> grid = Arrays.asList("1", "1", "1", "1");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "4x1 grid with four ones should be reachable by non-adjacent vertical pairings");
    }

    @Test
    public void testSingleRowThreeSuffixPrefixUnreachable() {
        List<String> grid = Collections.singletonList("011");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x3 grid '011' should be unreachable due to adjacent ones");
    }

    @Test
    public void testSingleRowPrefixAdjacentUnreachable() {
        List<String> grid = Collections.singletonList("110");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x3 grid '110' should be unreachable due to adjacent ones");
    }

    @Test
    public void testSingleRowFiveOnesOddUnreachable() {
        List<String> grid = Collections.singletonList("11111");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x5 grid '11111' should be unreachable (odd count)");
    }

    @Test
    public void testLargeSingleRowFarOnesReachable() {
        int length = 50;
        StringBuilder sb = new StringBuilder();
        sb.append('1');
        for (int i = 0; i < length - 2; i++) {
            sb.append('0');
        }
        sb.append('1');
        String row = sb.toString();
        List<String> grid = Collections.singletonList(row);
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x50 grid with ones at ends should be reachable");
    }

    @Test
    public void testLargeSingleRowAlternatingUnreachable() {
        int length = 50;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append((i % 2 == 0) ? '1' : '0');
        }
        String row = sb.toString();
        List<String> grid = Collections.singletonList(row);
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x50 alternating pattern should be unreachable (odd number of ones)");
    }

    @Test
    public void testTwoByThreeDiagonalPatternReachable() {
        List<String> grid = Arrays.asList("001", "100");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x3 grid with diagonal ones should be reachable");
    }

    @Test
    public void testTwoByFourCornerPairsReachable() {
        List<String> grid = Arrays.asList("1001", "1001");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x4 grid with corner ones should be reachable");
    }

    @Test
    public void testMultipleNewConfigurations() {
        int length = 50;
        StringBuilder sbFar = new StringBuilder();
        sbFar.append('1');
        for (int i = 0; i < length - 2; i++) {
            sbFar.append('0');
        }
        sbFar.append('1');
        String farRow = sbFar.toString();

        StringBuilder sbAlt = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sbAlt.append((i % 2 == 0) ? '1' : '0');
        }
        String altRow = sbAlt.toString();

        List<List<String>> input = Arrays.asList(
                Arrays.asList("1", "1"),
                Arrays.asList("1", "0", "1"),
                Collections.singletonList(farRow),
                Collections.singletonList(altRow),
                Arrays.asList("001", "100"),
                Arrays.asList("1001", "1001")
        );
        List<String> expected = Arrays.asList("NO", "YES", "YES", "NO", "YES", "YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "Mixed new configurations should match expected results");
    }

    @Test
    public void testTwoByThreeTShape() {
        List<String> grid = Arrays.asList("010", "111");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x3 unpairable even four ones should be unreachable");
    }

    @Test
    public void testThreeByTwoRotatedTShape() {
        List<String> grid = Arrays.asList("10", "11", "10");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("NO");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x3 unpairable even four ones should be unreachable");
    }

    @Test
    public void testFiveByFiveTShapeAndPair() {
        List<String> grid = Arrays.asList("00011", "01000", "11100");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x3 unpairable even four ones should be unreachable");
    }

    @Test
    public void testDonut() {
        List<String> grid = Arrays.asList("111", "101", "111");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x3 unpairable even four ones should be unreachable");
    }

    @Test
    public void testConcaveShape() {
        List<String> grid = Arrays.asList("0111", "1100", "1110");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "2x3 unpairable even four ones should be unreachable");
    }

    @Test
    public void testCrossPatternReachable() {
        List<String> grid = Arrays.asList("010", "101", "010");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "3x3 cross pattern of four non-adjacent ones should be reachable");
    }

    @Test
    public void testSingleRowPatternReachable() {
        List<String> grid = Collections.singletonList("1010");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "1x4 grid '1010' should be reachable via two non-adjacent operations");
    }

    @Test
    public void testSingleColumnPatternReachable() {
        List<String> grid = Arrays.asList("1", "0", "1", "0");
        List<List<String>> input = Collections.singletonList(grid);
        List<String> expected = Collections.singletonList("YES");
        List<String> actual = GridActivation.gridActivation(input);
        assertEquals(expected, actual, "4x1 grid '1','0','1','0' should be reachable");
    }

    // Main method to run tests
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(GridActivationTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}
