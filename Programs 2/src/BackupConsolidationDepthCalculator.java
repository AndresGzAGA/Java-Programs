public class BackupConsolidationDepthCalculator {

    public static int getMaxMergeCount(int snapshotCount) {
        if (snapshotCount < 1) {
            throw new IllegalArgumentException("Snapshot count must be positive");
        }

        if (snapshotCount == 1) {
            return 0;
        }

        // The maximum number of merges follows a pattern related to Fibonacci numbers
        // We need to find the largest Fibonacci number <= snapshotCount
        int a = 1, b = 1;
        int maxMerges = 0;

        while (b <= snapshotCount) {
            int c = a + b;
            a = b;
            b = c;
            maxMerges++;
        }

        return maxMerges;
    }
}
