import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class GuildCaravanPlanner {

    public long getMinimumTotalCost(List<Integer> guildSizes) {
        // Input validation
        if (guildSizes == null) {
            throw new IllegalArgumentException("Guild sizes list cannot be null");
        }

        if (guildSizes.isEmpty()) {
            return 0L;
        }

        // Create a defensive copy and validate elements
        // Long sizes type so that no overflow of Integers occur
        List<Long> sizes = new ArrayList<>();
        for (Integer size : guildSizes) {
            if (size == null) {
                throw new IllegalArgumentException("Guild size cannot be null");
            }
            if (size < 0) {
                throw new IllegalArgumentException("Guild size cannot be negative: " + size);
            }
            sizes.add((long) size);
        }

        // Sort the guild sizes for the greedy pairing algorithm
        Collections.sort(sizes);

        // Generate candidate capacities: individual sizes and sums of pairs
        Set<Long> candidateCapacities = new HashSet<>(sizes);
        int n = sizes.size();

        // Add sums of all distinct pairs
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long sum = sizes.get(i) + sizes.get(j);
                candidateCapacities.add(sum);
            }
        }

        // Ensure we include the plateau boundary (sum of two largest)
        long largest = sizes.get(sizes.size() - 1);
        long secondLargest = sizes.size() > 1 ? sizes.get(sizes.size() - 2) : 0;
        long plateauSum = largest + secondLargest;
        candidateCapacities.add(plateauSum);


        long minCost = Long.MAX_VALUE;

        // Find minimum cost across all viable capacities
        for (long capacity : candidateCapacities) {
            if (capacity < largest) {
                continue; // Capacity must accommodate the largest guild
            }

            long runs = calculateRuns(sizes, capacity);
            long cost = capacity * runs;
            minCost = Math.min(minCost, cost);
        }

        return minCost;
    }

    private long calculateRuns(List<Long> sortedSizes, long capacity) {
        int left = 0;
        int right = sortedSizes.size() - 1;
        int runs = 0;

        while (left <= right) {
            if (left == right) {
                // Single guild remaining
                runs++;
                break;
            }

            if ((long) sortedSizes.get(left) + sortedSizes.get(right) <= capacity) {
                // Pair smallest with largest
                left++;
            }
            // Process next guild from the right
            right--;
            runs++;
        }

        return runs;
    }
}
