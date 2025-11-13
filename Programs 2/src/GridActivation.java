import java.util.List;
import java.util.ArrayList;

public class GridActivation {
    public static List<String> gridActivation(List<List<String>> targetGrids) {
        List<String> results = new ArrayList<>();

        for (List<String> grid : targetGrids) {
            if (isReachable(grid)) {
                results.add("YES");
            } else {
                results.add("NO");
            }
        }

        return results;
    }

    private static boolean isReachable(List<String> grid) {
        int rows = grid.size();
        int cols = grid.get(0).length();

        // Count the number of '1's in the grid
        int countOnes = 0;
        for (String row : grid) {
            for (char cell : row.toCharArray()) {
                if (cell == '1') {
                    countOnes++;
                }
            }
        }

        // The number of '1's must be even because we flip two cells at a time
        if (countOnes % 2 != 0) {
            return false;
        }

        // If there are only two 1's, check if these are neighbors.
        if (countOnes == 2) {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (grid.get(i).charAt(j) == '1') {
                        // Check right neighbor
                        if (j < cols - 1 && grid.get(i).charAt(j + 1) == '1') {
                            return false;
                        } // Check bottom neighbor
                        if (i < rows - 1 && grid.get(i + 1).charAt(j) == '1') {
                            return false;
                        }
                        // Not neighbors, return true
                        return true;
                    }
                }
            }
        }

        // If there are only four 1's, check if these form a "T" (that may be rotated).
        int countLegs; // Legs that neighbor a single 1 that represents the center of the "T".
        int countChecked = 0;
        if (countOnes == 4) {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (grid.get(i).charAt(j) == '1') {
                        countChecked++;
                        countLegs = 0;
                        // Check right neighbor
                        if (j < cols - 1 && grid.get(i).charAt(j + 1) == '1') {
                            countLegs++;
                        }
                        // Check left neighbor
                        if (j > 0 && grid.get(i).charAt(j - 1) == '1') {
                            countLegs++;
                        }
                        // Check bottom neighbor
                        if (i < rows - 1 && grid.get(i + 1).charAt(j) == '1') {
                            countLegs++;
                        }
                        // Check upper neighbor
                        if (i > 0 && grid.get(i - 1).charAt(j) == '1') {
                            countLegs++;
                        }
                        // If a "1" has three legs, then it forms a "T" (possibly rotated).
                        if (countLegs == 3) {
                            return false;
                        }
                        if (countChecked == 4) {
                            // Stop the loop, no "T" shape was found for the set of four 1's.
                            return true;
                        }
                    }
                }
            }
        }

        // In any other case, the operations are possible.
        return true;
    }

}

