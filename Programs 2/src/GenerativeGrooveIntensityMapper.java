import java.util.*;

public class GenerativeGrooveIntensityMapper {

    private GenerativeGrooveIntensityMapper() {}

    public static double calculateExpectedLoudness(List<Integer> stepWeights, List<Integer> accentPositions) {
        if (stepWeights == null || accentPositions == null) {
            throw new NullPointerException("Input lists cannot be null");
        }
        if (stepWeights.isEmpty()) {
            throw new IllegalArgumentException("Step weights list cannot be empty");
        }
        if (accentPositions.isEmpty()) {
            throw new IllegalArgumentException("Accent positions list cannot be empty");
        }

        int n = stepWeights.size();
        Set<Integer> uniqueAccents = new HashSet<>(accentPositions);
        List<Integer> accents = new ArrayList<>(uniqueAccents);
        int k = accents.size();

        for (int w : stepWeights) {
            if (w < 0) throw new IllegalArgumentException("Step weights must be non-negative");
        }
        for (int pos : accents) {
            if (pos < 0 || pos >= n) {
                throw new IllegalArgumentException("Accent position out of bounds");
            }
        }

        long totalSubsets = (1L << k) - 1;
        double expectedTotal = 0.0;

        for (int step = 0; step < n; step++) {
            int weight = stepWeights.get(step);
            if (weight == 0) continue;

            // group accents by distance
            Map<Integer, Integer> distCount = new HashMap<>();
            for (int accent : accents) {
                int direct = Math.abs(step - accent);
                int wrapped = n - direct;
                int d = Math.min(direct, wrapped);
                distCount.put(d, distCount.getOrDefault(d, 0) + 1);
            }

            List<Integer> sortedDistances = new ArrayList<>(distCount.keySet());
            Collections.sort(sortedDistances);

            double expDist = 0.0;
            int used = 0;
            for (int d : sortedDistances) {
                int g = distCount.get(d);
                long favorable = ( (1L << g) - 1 ) * (1L << (k - used - g));
                double prob = (double) favorable / totalSubsets;
                expDist += d * prob;
                used += g;
            }
            expectedTotal += weight * expDist;
        }
        return expectedTotal;
    }
}
