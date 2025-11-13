//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.*;

class Solution {

    public int weight_flip(boolean[][] matrix, int i1, int i2, int j1, int j2) {
        // Compute the weight if we flip all values of matrix defined by the rectangle whose corners are (i1,j1) and (i2,j2)
        int weight = 0;

        for (int i = i1; i <= i2; i++) {
            for (int j = j1; j <= j2; j++) {
                if (matrix[i][j]) {
                    weight++;
                }
                else {
                    weight--;
                }
            }
        }

        return weight;
    }

    public boolean[][] flip(boolean[][] matrix, int i1, int i2, int j1, int j2) {
        // Flip all values of matrix defined by the rectangle whose corners are (i1,j1) and (i2,j2)
        boolean[][] new_matrix = new boolean[matrix.length][matrix[0].length];

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[0].length; j++) {
                if (i >= i1 & i <= i2 & j >= j1 & j <= j2) {
                    new_matrix[i][j] = !matrix[i][j];
                }
                else {
                    new_matrix[i][j] = matrix[i][j];
                }
            }
        }

        return new_matrix;
    }

    public boolean all_false(boolean[][] matrix) {
        for (int i=0; i < matrix.length; i++) {
            for (int j=0; j < matrix[i].length; j++) {
                if (matrix[i][j]) {
                    return false;
                }
            }
        }
        return true;
    }

    public int solve(int m, int n, boolean[][] matrix) {

        // m = matrix.length
        // n = matrix.length[0]
        int count = 0;
        boolean[][] new_matrix = new boolean[matrix.length][matrix[0].length];
        List<int[]> trueCoords = new ArrayList<int[]>();
        TreeSet<Integer> treeI = new TreeSet<Integer>();
        TreeSet<Integer> treeJ = new TreeSet<Integer>();

        for (int i=0; i < matrix.length; i++) {
            for (int j=0; j < matrix[i].length; j++) {
                new_matrix[i][j] = matrix[i][j];
                if (matrix[i][j]) {
                    int[] coord = {i,j};
                    trueCoords.add(coord);
                    treeI.add(i);
                    treeJ.add(j);
                }
            }
        }

        if (trueCoords.size() == 0) {
            return 0;
        }

        int[] trueI = treeI.stream().mapToInt(Integer::intValue).toArray();
        int[] trueJ = treeJ.stream().mapToInt(Integer::intValue).toArray();

        int i1;
        int i2;
        int j1;
        int j2;
        int weight;
        int max_i1 = trueI[0];
        int max_i2 = trueI[0];;
        int max_j1= trueJ[0];;;
        int max_j2= trueJ[0];;;
        int max_weight;

        boolean[][] matrix_branch = new boolean[m][n];
        int min_count_branch = trueCoords.size();
        int count_branch = trueCoords.size();

        while (!all_false(new_matrix) & count < trueCoords.size()) {
            max_weight = 0;
            count++;
            for (int p1 = 0; p1 < trueI.length; p1++) {
                i1 = trueI[p1];
                for (int p2 = p1; p2 < trueI.length; p2++) {
                    i2 = trueI[p2];
                    for (int q1 = 0; q1 < trueJ.length; q1++) {
                        j1 = trueJ[q1];
                        for (int q2 = q1; q2 < trueJ.length; q2++) {
                            j2 = trueJ[q2];

                            weight = weight_flip(new_matrix, i1, i2, j1, j2);
                            if (weight == max_weight) {
                                matrix_branch = flip(new_matrix, i1, i2, j1, j2);
                                count_branch = count + solve(m, n, matrix_branch);
                                if (count_branch < min_count_branch) {
                                    min_count_branch = count_branch;
                                }
                            }
                            else if (weight > max_weight) {
                                max_i1 = i1;
                                max_i2 = i2;
                                max_j1 = j1;
                                max_j2 = j2;
                                max_weight = weight;
                            }
                        }
                    }
                }
            }
            new_matrix = flip(new_matrix, max_i1, max_i2, max_j1, max_j2);
        }

        if (count < min_count_branch) {
            return count;
        }
        return min_count_branch;
    }

}

public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.

        /*
        Solution solution = new Solution();

        System.out.println("Matrix 1:");
        boolean[][] matrix1 = {{true,true},{true,true}};
        System.out.println(solution.solve(2,2,matrix1));

        System.out.println("Matrix 2:");
        boolean[][] matrix2 = {{false,false},{false,false}};
        System.out.println(solution.solve(2,2,matrix2));

        System.out.println("Matrix 3:");
        boolean[][] matrix3 = {{true,false},{false,true}};
        System.out.println(solution.solve(2,2,matrix3));

        System.out.println("Matrix 4:");
        boolean[][] matrix4 = {
                {true,false,true},
                {true,true,true},
                {true,false,true}};
        System.out.println(solution.solve(3,3,matrix4));

        System.out.println("Matrix 5:");
        boolean[][] matrix5 = {
                {true,false,true},
                {false,true,false},
                {true,false,true}};
        System.out.println(solution.solve(2,2,matrix5));

        System.out.println("Matrix 6:");
        boolean[][] matrix6 = {
                {true,false,true},
                {false,true,false},
                {false,false,false}};
        System.out.println(solution.solve(2,2,matrix6));*/

        //System.out.println(Arrays.deepToString(matrix4));
        System.out.println(1 << 28);

    }
}