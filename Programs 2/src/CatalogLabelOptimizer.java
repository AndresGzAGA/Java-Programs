import java.util.*;

public class CatalogLabelOptimizer {

    public int minimalImbalance(List<Integer> labels, int k) {
        if (labels == null) {
            throw new NullPointerException("Labels cannot be null");
        }
        if (k < 0) {
            throw new IllegalArgumentException("Budget cannot be negative");
        }
        if (labels.isEmpty()) {
            return 0;
        }

        // Create a frequency map of labels
        Map<Integer, Integer> freqMap = new HashMap<>();
        for (int label : labels) {
            freqMap.put(label, freqMap.getOrDefault(label, 0) + 1);
        }

        // Find the smallest missing non-negative integer
        int m = findSmallestMissingNonNegative(freqMap);

        // Calculate initial imbalance
        int u = freqMap.size();
        int imbalance = u - m;

        // Strategy: Use operations to maximize the missing minimum non-negative integer
        // while taking the smallest number above the minimum non-negative integer whose value + 1 is not in the key set.
        // At worst, it will maintain the imbalance as the same.
        // At best, it will decrease it by 1 for each operation
        while (k > 0 && imbalance > 0) {
            // int maxKey = Collections.max(freqMap.keySet());
            /*Set<Integer> keySet = freqMap.keySet();
            int optimalKeyAboveM = Collections.max(keySet);
            for (int key : keySet) {
                if (optimalKeyAboveM == m+1 || optimalKeyAboveM <= m) {
                    break; // Already the best possible value
                }
                if (key > m && key < optimalKeyAboveM) {
                    optimalKeyAboveM = key;
                }
            }
            // Repeatedly replace with the minimum value + 1 if in set, since this is more optimal
            while (keySet.contains(optimalKeyAboveM +1)) {
                optimalKeyAboveM++;
            }*/

            //Set<Integer> keySetAboveM = freqMap.keySet().stream().filter(num -> num > m).collect(Collectors.toSet());
            Set<Integer> keySet = freqMap.keySet();
            TreeSet<Integer> sortedSet = new TreeSet<>(keySet); // Set sorted in ascending order
            int optimalKeyAboveM = sortedSet.pollLast(); // Remove the largest element
            int keyFrequency = freqMap.get(optimalKeyAboveM);
            int newOptimalKeyAboveM = optimalKeyAboveM;

            // If already repeated, not optimal move. See if there is a lower one that is above m.
            while (keyFrequency > 1 && !sortedSet.isEmpty()) {
                newOptimalKeyAboveM = sortedSet.pollLast();
                if (newOptimalKeyAboveM <= m+k) {
                    break;
                }
                optimalKeyAboveM = newOptimalKeyAboveM;
                keyFrequency = freqMap.get(optimalKeyAboveM);
            }

            if (keyFrequency == 1) {
                freqMap.remove(optimalKeyAboveM);
            }
            else {
                freqMap.put(optimalKeyAboveM, keyFrequency-1);
            }

            freqMap.put(m, 1);

            u = freqMap.size();
            m = findSmallestMissingNonNegative(freqMap);
            imbalance = u-m;
            k--;
        }

        return imbalance;
    }

    private int findSmallestMissingNonNegative(Map<Integer,Integer> freqMap) {
        int m = 0;
        while (freqMap.containsKey(m)) {
            m++;
        }
        return m;
    }

    public List<Integer> minimalImbalanceForAll(List<List<Integer>> snapshots, List<Integer> operationBudgets) {
        if (snapshots == null || operationBudgets == null) {
            throw new NullPointerException("Input lists cannot be null");
        }
        if (snapshots.size() != operationBudgets.size()) {
            throw new IllegalArgumentException("Snapshots and budgets must have the same size");
        }
        for (Integer budget : operationBudgets) {
            if (budget == null) {
                throw new NullPointerException("Budgets cannot contain null elements");
            }
            if (budget < 0) {
                throw new IllegalArgumentException("Budgets cannot contain negative elements");
            }
        }

        List<Integer> results = new ArrayList<>();
        for (int i = 0; i < snapshots.size(); i++) {
            List<Integer> snapshot = snapshots.get(i);
            if (snapshot == null) {
                throw new NullPointerException("Snapshot cannot be null");
            }
            int k = operationBudgets.get(i);
            results.add(minimalImbalance(snapshot, k));
        }
        return results;
    }

    public static void main(String[] args) {
        CatalogLabelOptimizer optimizer = new CatalogLabelOptimizer();
        List<Integer> labels = Arrays.asList(0, 2, 2, 3);
        int k = 1;
        int expected = 0;
        int actual = optimizer.minimalImbalance(labels, k);
        System.out.println(actual);
    }
}
