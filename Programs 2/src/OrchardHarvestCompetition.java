import java.util.*;

public class OrchardHarvestCompetition {
    public static long[] computeFruits(long R, long C, long[] treeRows, long[] treeCols, char[] commands, long[] values) {
        // --- Input Validation ---
        if (R <= 0 || C <= 0)
            throw new IllegalArgumentException("Grid size must be positive");
        if (treeRows == null || treeCols == null)
            throw new NullPointerException("Tree arrays cannot be null");
        if (commands == null || values == null)
            throw new NullPointerException("Commands/values cannot be null");
        if (treeRows.length != treeCols.length)
            throw new IllegalArgumentException("Tree row/col array length mismatch");
        if (commands.length != values.length)
            throw new IllegalArgumentException("Command/value array length mismatch");

        for (int i = 0; i < treeRows.length; i++) {
            if (treeRows[i] < 1 || treeRows[i] > R || treeCols[i] < 1 || treeCols[i] > C)
                throw new IllegalArgumentException("Tree coordinates out of bounds");
        }
        for (long v : values) {
            if (v < 0)
                throw new IllegalArgumentException("Negative harvest values are invalid");
        }
        for (char cmd : commands) {
            if ("UDLR".indexOf(cmd) == -1)
                throw new IllegalArgumentException("Invalid command: " + cmd);
        }

        // --- Original Optimized Logic ---
        Map<Long, Set<Long>> rowToCols = new HashMap<>();
        Map<Long, Set<Long>> colToRows = new HashMap<>();
        Set<String> alive = new HashSet<>();
        int n = treeRows.length;
        for (int i = 0; i < n; i++) {
            long r = treeRows[i], c = treeCols[i];
            rowToCols.computeIfAbsent(r, k -> new HashSet<>()).add(c);
            colToRows.computeIfAbsent(c, k -> new HashSet<>()).add(r);
            alive.add(r + "#" + c);
        }

        long[] score = new long[2];
        int player = 0;

        for (int idx = 0; idx < commands.length; idx++) {
            char cmd = commands[idx];
            long val = values[idx];
            switch (cmd) {
                case 'U':
                    for (long row = 1; row <= val && row <= R; row++) {
                        Set<Long> cols = rowToCols.get(row);
                        if (cols == null) continue;
                        for (long col : new ArrayList<>(cols)) {
                            String key = row + "#" + col;
                            if (alive.remove(key)) {
                                score[player]++;
                                colToRows.get(col).remove(row);
                            }
                        }
                        cols.clear();
                    }
                    break;
                case 'D':
                    for (long row = Math.max(1, R - val + 1); row <= R; row++) {
                        Set<Long> cols = rowToCols.get(row);
                        if (cols == null) continue;
                        for (long col : new ArrayList<>(cols)) {
                            String key = row + "#" + col;
                            if (alive.remove(key)) {
                                score[player]++;
                                colToRows.get(col).remove(row);
                            }
                        }
                        cols.clear();
                    }
                    break;
                case 'L':
                    for (long col = 1; col <= val && col <= C; col++) {
                        Set<Long> rows = colToRows.get(col);
                        if (rows == null) continue;
                        for (long row : new ArrayList<>(rows)) {
                            String key = row + "#" + col;
                            if (alive.remove(key)) {
                                score[player]++;
                                rowToCols.get(row).remove(col);
                            }
                        }
                        rows.clear();
                    }
                    break;
                case 'R':
                    for (long col = Math.max(1, C - val + 1); col <= C; col++) {
                        Set<Long> rows = colToRows.get(col);
                        if (rows == null) continue;
                        for (long row : new ArrayList<>(rows)) {
                            String key = row + "#" + col;
                            if (alive.remove(key)) {
                                score[player]++;
                                rowToCols.get(row).remove(col);
                            }
                        }
                        rows.clear();
                    }
                    break;
            }
            player = 1 - player;
        }
        return score;
    }
}
