import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class OrchardHarvestCompetitionTest {
    // ========== Standard/Functional Tests ==========

    @Test public void testExample1() {
        /* Orchard Grid:
        [[1,0,0,0,0],
         [0,0,1,0,0],
         [0,0,0,0,0],
         [0,1,0,0,0],
         [0,0,0,0,1]]
        */
        long R = 5, C = 5;
        long[] treeRows = {1,2,4,5}, treeCols = {1,3,2,5};
        // Grab and remove: Up - first 2 rows, Right - last 3 cols, Down - last 1 row, Left - first 1 col
        char[] commands = {'U','R','D','L'};
        long[] values = {2,3,1,1};
        long[] expected = {2, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
    }
    @Test public void testExample2() {
        /* Orchard Grid:
        [[0,1,0,0],
         [0,0,0,0],
         [0,0,0,1],
        */
        long R = 3, C = 4;
        long[] treeRows = {1,3}, treeCols = {2,4};
        // Grab and remove: Left - first 1 col, Down - last 1 row, Up - first 1 row
        char[] commands = {'L','D','U'};
        long[] values = {1,1,1};
        long[] expected = {1, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
    }
    @Test public void testRandomOrderOfTrees() {
        long R = 5, C = 5;
        long[] treeRows = {5,1,4,2}, treeCols = {5,1,2,3};
        char[] commands = {'U','R','D','L'};
        long[] values = {2,3,1,1};
        long[] expected = {2, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
    }
    @Test public void testSingleTreeNeverHarvested() {
        long R = 3, C = 3;
        long[] treeRows = {2}, treeCols = {2};
        char[] commands = {'U','D','L'};
        long[] values = {1,1,1};
        long[] expected = {0,0};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testRemoveByBobOnly() {
        long R = 5, C = 5;
        long[] treeRows = {3}, treeCols = {3};
        char[] commands = {'U','R'};
        long[] values = {2,3};
        long[] expected = {0, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testSingleCommandBottomHarvest() {
        long R = 3, C = 3;
        long[] treeRows = {3}, treeCols = {2};
        char[] commands = {'D'};
        long[] values = {1};
        long[] expected = {1, 0};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testSmallOrchard2x2() {
        long R = 2, C = 2;
        long[] treeRows = {1,1,2,2}, treeCols = {1,2,1,2};
        char[] commands = {'U','L'};
        long[] values = {1,1};
        long[] expected = {2, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testAllTreesInOneHarvest() {
        long R = 5, C = 3;
        long[] treeRows = {1,2,3,4,5}, treeCols = {2,2,2,2,2};
        char[] commands = {'L'};
        long[] values = {2};
        long[] expected = {5, 0};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testUnevenHarvestNoTreeRemoval() {
        long R = 5, C = 5;
        long[] treeRows = {3}, treeCols = {3};
        char[] commands = {'U','R','D'};
        long[] values = {1,1,2};
        long[] expected = {0, 0};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testNoCommandsEmptyArrays() {
        long R = 10, C = 10;
        long[] treeRows = {2,5,9}, treeCols = {1,10,5};
        char[] commands = {};
        long[] values = {};
        long[] expected = {0, 0};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testAlternateHorizontalVertical() {
        long R = 4, C = 4;
        long[] treeRows = {1,2,3,4}, treeCols = {1,2,3,4};
        char[] commands = {'R','U'};
        long[] values = {3,1};
        long[] expected = {3, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testComplexMixedHarvest() {
        long R = 6, C = 6;
        long[] treeRows = {1,1,6,6,3}, treeCols = {1,6,1,6,3};
        char[] commands = {'U','L','D','R'};
        long[] values = {1,1,2,1};
        long[] expected = {3, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testLargeOrchardHugeCoordinates() {
        long R = 1_000_000_000, C = 1_000_000_000;
        long[] treeRows = {12345}, treeCols = {67890};
        char[] commands = {'L','U'};
        long[] values = {50000,20000};
        long[] expected = {0, 1};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testNoTreesNoCommands() {
        long R = 50, C = 50;
        long[] treeRows = {}, treeCols = {};
        char[] commands = {};
        long[] values = {};
        long[] expected = {0, 0};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }
    @Test public void testNoTreesHarvestCommands() {
        long R = 100, C = 100;
        long[] treeRows = {}, treeCols = {};
        char[] commands = {'U','L','D','R'};
        long[] values = {10,20,5,15};
        long[] expected = {0, 0};
        assertArrayEquals(expected,
                OrchardHarvestCompetition.computeFruits(R, C, treeRows, treeCols, commands, values));
        }

    // ========== Exception and Edge Case Robustness ==========

    @Test void testZeroGridShouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(0,10,new long[]{},new long[]{},new char[]{},new long[]{}));
    }
    @Test void testNullTreeRowsShouldThrow() {
        assertThrows(NullPointerException.class, () ->
                OrchardHarvestCompetition.computeFruits(3,3,null,new long[]{2},new char[]{'U'},new long[]{1}));
    }
    @Test void testNullTreeColsShouldThrow() {
        assertThrows(NullPointerException.class, () ->
                OrchardHarvestCompetition.computeFruits(3,3,new long[]{2},null,new char[]{'U'},new long[]{1}));
    }
    @Test void testNullCommandsShouldThrow() {
        assertThrows(NullPointerException.class, () ->
                OrchardHarvestCompetition.computeFruits(3,3,new long[]{2},new long[]{2},null,new long[]{1}));
    }
    @Test void testNullValuesShouldThrow() {
        assertThrows(NullPointerException.class, () ->
                OrchardHarvestCompetition.computeFruits(3,3,new long[]{2},new long[]{2},new char[]{'U'},null));
    }
    @Test void testTreeRowsColsLengthMismatchShouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(3,3,new long[]{1,2},new long[]{2},new char[]{'U'},new long[]{1}));
    }
    @Test void testCommandsValuesLengthMismatchShouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(3,3,new long[]{1},new long[]{2},new char[]{'U','D'},new long[]{1}));
    }
    @Test void testNegativeGridSizeThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(-5,10,new long[]{},new long[]{},new char[]{},new long[]{}));
    }
    @Test void testOutOfBoundsTreeShouldThrow() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(3,3,new long[]{1,4},new long[]{2,2},new char[]{'U'},new long[]{1}));
    }
    @Test void testNegativeCoordinateValueThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(5,5,new long[]{-1},new long[]{1},new char[]{'U'},new long[]{1}));
    }
    @Test void testInvalidCommandWithTreesThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(5,5,new long[]{2},new long[]{2},new char[]{'X'},new long[]{1}));
    }
    @Test void testNegativeHarvestValueThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                OrchardHarvestCompetition.computeFruits(5,5,new long[]{1},new long[]{1},new char[]{'U'},new long[]{-1}));
    }
    @Test void testZeroValueHarvestWithTreesShouldNotThrowOrCount() {
        assertArrayEquals(new long[]{0,0},
                OrchardHarvestCompetition.computeFruits(5,5,new long[]{1,2,3},new long[]{1,2,3},new char[]{'U','L'},new long[]{0,0}));
    }
}