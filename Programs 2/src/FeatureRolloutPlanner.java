import java.util.*;

public class FeatureRolloutPlanner {

    public static int maxFeaturesReleased(List<Integer> sprintBudgets,
                                   List<Integer> featureThresholds,
                                   List<Integer> featureCosts,
                                   List<Integer> featureDeadlines) {
        if (sprintBudgets == null || featureThresholds == null || featureCosts == null || featureDeadlines == null) {
            throw new IllegalArgumentException("Input lists must not be null");
        }
        int numFeatures = featureCosts.size();
        if (featureThresholds.size() != numFeatures || featureDeadlines.size() != numFeatures) {
            throw new IllegalArgumentException("Feature property lists must have the same size");
        }
        for (int budget : sprintBudgets) {
            if (budget < 0) {
                throw new IllegalArgumentException("Sprint budget cannot be negative");
            }
        }
        for (int i = 0; i < numFeatures; i++) {
            if (featureThresholds.get(i) < 0) {
                throw new IllegalArgumentException("Feature threshold cannot be negative");
            }
            if (featureCosts.get(i) < 0) {
                throw new IllegalArgumentException("Feature cost cannot be negative");
            }
            if (featureDeadlines.get(i) < 0) {
                throw new IllegalArgumentException("Feature deadline cannot be negative");
            }
        }

        int n = sprintBudgets.size();
        if (n == 0 || numFeatures == 0) {
            return 0;
        }

        int[] cumulativeBudget = new int[n];
        cumulativeBudget[0] = sprintBudgets.get(0);
        for (int i = 1; i < n; i++) {
            cumulativeBudget[i] = cumulativeBudget[i - 1] + sprintBudgets.get(i);
        }

        List<Feature> features = new ArrayList<>();
        for (int i = 0; i < numFeatures; i++) {
            features.add(new Feature(featureThresholds.get(i), featureCosts.get(i), featureDeadlines.get(i)));
        }

        Collections.sort(features, new Comparator<Feature>() {
            @Override
            public int compare(Feature f1, Feature f2) {
                if (f1.deadline != f2.deadline) {
                    return Integer.compare(f1.deadline, f2.deadline);
                }
                return Integer.compare(f1.cost, f2.cost);
            }
        });

        int totalSpent = 0;
        int count = 0;
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Comparator.reverseOrder());

        for (Feature feature : features) {
            boolean canRelease = false;
            int deadline = feature.deadline;
            int maxSprint = Math.min(deadline, n - 1);
            for (int s = maxSprint; s >= 0; s--) {
                if (sprintBudgets.get(s) >= feature.threshold) {
                    if (cumulativeBudget[s] - totalSpent >= feature.cost) {
                        canRelease = true;
                        break;
                    }
                }
            }

            if (canRelease) {
                totalSpent += feature.cost;
                count++;
                maxHeap.offer(feature.cost);
            } else if (!maxHeap.isEmpty() && maxHeap.peek() > feature.cost) {
                int removedCost = maxHeap.poll();
                totalSpent -= removedCost;

                for (int s = maxSprint; s >= 0; s--) {
                    if (sprintBudgets.get(s) >= feature.threshold) {
                        if (cumulativeBudget[s] - totalSpent >= feature.cost) {
                            canRelease = true;
                            break;
                        }
                    }
                }

                if (canRelease) {
                    totalSpent += feature.cost;
                    maxHeap.offer(feature.cost);
                } else {
                    totalSpent += removedCost;
                    maxHeap.offer(removedCost);
                }
            }
        }

        return count;
    }

    private static class Feature {
        int threshold;
        int cost;
        int deadline;

        Feature(int threshold, int cost, int deadline) {
            this.threshold = threshold;
            this.cost = cost;
            this.deadline = deadline;
        }
    }

    public static void main(String[] args) {

        // Budgets: [3,1,3]; funds over time: 3,4,7
        // Features:
        // X: th=3, cost=3, d=1  (eligible at s0 only, since s1 capacity=1)
        // Y: th=3, cost=3, d=2  (eligible at s0 or s2, not at s1)
        // Z: th=1, cost=1, d=2  (eligible at s0,s1,s2)
        // Optimal: X at s0, Z at s1, Y at s2 -> total 3
        int result = maxFeaturesReleased(
                Arrays.asList(2, 1, 2),
                Arrays.asList(2, 2, 1, 1, 1),
                Arrays.asList(2, 2, 1, 1, 1),
                Arrays.asList(0, 2, 2, 1, 1)
        );

        System.out.println(result);
    }
}
