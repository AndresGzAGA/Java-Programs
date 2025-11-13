import java.util.*;

public class BackupJobBundler {

    public int calculateMinimumCost(Map<String, List<Integer>> volumesByProductLine) {
        List<Integer> nonZeroTotals = new ArrayList<>();
        int Z = 0;
        for (List<Integer> volumes : volumesByProductLine.values()) {
            int total = 0;
            for (int vol : volumes) {
                total += vol;
            }
            if (total == 0) {
                Z++;
            } else {
                nonZeroTotals.add(total);
            }
        }

        if (nonZeroTotals.isEmpty()) {
            return 0;
        }

        Collections.sort(nonZeroTotals, Collections.reverseOrder());
        int M = nonZeroTotals.get(0);

        Set<Integer> candidates = new HashSet<>();
        candidates.add(M);
        int n = nonZeroTotals.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                int sum = nonZeroTotals.get(i) + nonZeroTotals.get(j);
                if (sum >= M) {
                    candidates.add(sum);
                }
            }
        }

        int minCost = Integer.MAX_VALUE;
        for (int s : candidates) {
            // if (s < M) continue;
            int left = 0;
            int right = n - 1;
            int jobs = 0;
            int singles = 0;
            while (left <= right) {
                if (left == right) {
                    jobs++;
                    singles++;
                    break;
                }
                if (nonZeroTotals.get(left) + nonZeroTotals.get(right) <= s) {
                    jobs++;
                    left++;
                    right--;
                } else {
                    jobs++;
                    singles++;
                    left++;
                }
            }
            int totalJobs = jobs;
            if (Z > singles) {
                totalJobs += (Z - singles + 1) / 2;
            }
            int cost = s * totalJobs;
            System.out.println(s);
            if (cost < minCost) {
                minCost = cost;
            }
        }

        return minCost;
    }

    public static void main(String[] args) {
        Map<String, List<Integer>> input = Map.of(
                "A", List.of(100),
                "B", List.of(1),
                "C", List.of(2)
        );
        // Negative volumes could be treated as 0 or throw exception
        // Implementation-dependent behavior
        BackupJobBundler bundler = new BackupJobBundler();
        int result = bundler.calculateMinimumCost(input);
        System.out.println(result);
    }
}