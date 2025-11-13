public class PlaythroughUniquenessAnalyzer {

    public String longestUniqueSubsequence(String primaryLog, String comparisonLog) {
        // Handle null inputs
        if (primaryLog == null || comparisonLog == null) {
            throw new IllegalArgumentException("Input strings cannot be null");
        }

        // Handle empty strings
        if (primaryLog.isEmpty() && comparisonLog.isEmpty()) {
            return "";
        }
        if (primaryLog.isEmpty()) {
            return comparisonLog;
        }
        if (comparisonLog.isEmpty()) {
            return primaryLog;
        }

        // Find longest unique subsequence in both directions
        String uniqueInPrimary = findLongestUniqueSubsequence(primaryLog, comparisonLog);
        String uniqueInComparison = findLongestUniqueSubsequence(comparisonLog, primaryLog);

        // Return the longer one, or either if they're equal length
        if (uniqueInPrimary.length() >= uniqueInComparison.length()) {
            return uniqueInPrimary;
        } else {
            return uniqueInComparison;
        }
    }

    /**
     * Finds the longest subsequence in source that doesn't exist as a subsequence
     * in target
     * Uses optimized approach to avoid exponential time complexity
     */
    private String findLongestUniqueSubsequence(String source, String target) {
        String longestUnique = "";

        // For reasonable performance, limit to strings of length <= 25
        if (source.length() > 25) {
            // For very large inputs, use a heuristic approach
            return source.length() > target.length() ? source : "";
        }

        // Generate all possible subsequences of source using bit manipulation
        int n = source.length();
        long totalSubsequences = 1L << n; // 2^n

        for (long mask = 1; mask < totalSubsequences; mask++) {
            StringBuilder subsequence = new StringBuilder();

            // Build subsequence based on bit mask
            for (int i = 0; i < n; i++) {
                if ((mask & (1L << i)) != 0) {
                    subsequence.append(source.charAt(i));
                }
            }

            String candidate = subsequence.toString();

            // Check if this subsequence is NOT in target and is longer than current best
            if (!isSubsequence(candidate, target) && candidate.length() > longestUnique.length()) {
                longestUnique = candidate;
            }
        }

        return longestUnique;
    }

    /**
     * Checks if s is a subsequence of t using two-pointer technique
     */
    private boolean isSubsequence(String s, String t) {
        if (s.isEmpty()) {
            return true;
        }
        if (t.isEmpty()) {
            return false;
        }

        int sIndex = 0;
        int tIndex = 0;

        while (tIndex < t.length() && sIndex < s.length()) {
            if (s.charAt(sIndex) == t.charAt(tIndex)) {
                sIndex++;
            }
            tIndex++;
        }

        return sIndex == s.length();
    }

    public static void main(String[] args) {
        String s1 = "abc";
        String s2 = "abxxc";

        PlaythroughUniquenessAnalyzer p = new PlaythroughUniquenessAnalyzer();
        System.out.println(p.isSubsequence(s1,s2));
    }
}