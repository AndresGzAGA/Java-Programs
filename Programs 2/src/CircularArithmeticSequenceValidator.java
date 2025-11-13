public class CircularArithmeticSequenceValidator {
    public boolean canTraverse(int[] p, int k) {
        int n = p.length;
        int[] positions = new int[n + 1];

        // Record the positions of each label
        for (int i = 0; i < n; i++) {
            positions[p[i]] = i;
        }

        // Check if the sequence is valid
        for (int i = 1; i < n; i++) {
            int currentPos = positions[i];
            int nextPos = positions[i + 1];

            // Calculate the step difference
            int step = (nextPos - currentPos + n) % n;

            // Check if the step is either k or n - k (for counterclockwise)
            if (step != k && step != n - k) {
                return false;
            }
        }

        return true;
    }
}
