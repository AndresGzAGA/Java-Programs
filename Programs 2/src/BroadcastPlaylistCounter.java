import java.util.ArrayList;
import java.util.List;

public class BroadcastPlaylistCounter {


    public long countPlaylistsInRange(int k, int minLen, int maxLen) {
        validateSingleRangeInputs(k, minLen, maxLen);
        if (maxLen < k) {
            return 0L;
        }
        long[] prefixTotals = buildPrefixTotals(k, maxLen);
        return computeRangeTotal(prefixTotals, k, minLen, maxLen);
    }

    public List<Long> countPlaylistsForRanges(int k, List<int[]> ranges) {
        validateMultipleRangeInputs(k, ranges);
        int maxLenOverall = findMaximumUpperBound(ranges);
        long[] prefixTotals = maxLenOverall >= 1 ? buildPrefixTotals(k, maxLenOverall) : null;
        List<Long> results = new ArrayList<>(ranges.size());
        for (int[] range : ranges) {
            results.add(computeRangeTotal(prefixTotals, k, range[0], range[1]));
        }
        return results;
    }

    private long[] buildPrefixTotals(int k, int upToLength) {
        long[] playlistsEndingWithMusic = new long[upToLength + 1];
        long[] playlistsEndingWithAdBlock = new long[upToLength + 1];
        long[] prefixTotals = new long[upToLength + 1];
        playlistsEndingWithMusic[0] = 1L;
        for (int length = 1; length <= upToLength; length++) {
            playlistsEndingWithMusic[length] = playlistsEndingWithMusic[length - 1] + playlistsEndingWithAdBlock[length - 1];
            if (length >= k) {
                playlistsEndingWithAdBlock[length] = playlistsEndingWithMusic[length - k];
            }
            long totalAtLength = playlistsEndingWithMusic[length] + playlistsEndingWithAdBlock[length] - 1L;
            prefixTotals[length] = prefixTotals[length - 1] + totalAtLength;
        }
        return prefixTotals;
    }

    private long computeRangeTotal(long[] prefixTotals, int k, int minLen, int maxLen) {
        if (maxLen < k) {
            return 0L;
        }
        if (prefixTotals == null) {
            return 0L;
        }
        int rangeStartInclusive = Math.max(1, minLen);
        if (rangeStartInclusive > maxLen) {
            return 0L;
        }
        return sumFromPrefix(prefixTotals, rangeStartInclusive, maxLen);
    }

    private int findMaximumUpperBound(List<int[]> ranges) {
        int maxEnd = 0;
        for (int[] r : ranges) {
            if (r[1] > maxEnd) {
                maxEnd = r[1];
            }
        }
        return maxEnd;
    }

    private long sumFromPrefix(long[] prefixTotals, int fromInclusive, int toInclusive) {
        return prefixTotals[toInclusive] - prefixTotals[fromInclusive - 1];
    }


    private void validateSingleRangeInputs(int k, int minLen, int maxLen) {
        if (k <= 0) {
            throw new IllegalArgumentException("Advertisement block size k must be positive, got: " + k);
        }
        if (k == Integer.MIN_VALUE || k == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Advertisement block size k is too extreme: " + k);
        }
        if (minLen < 0) {
            throw new IllegalArgumentException("Minimum length must be non-negative, got: " + minLen);
        }
        if (maxLen < 0) {
            throw new IllegalArgumentException("Maximum length must be non-negative, got: " + maxLen);
        }
        if (minLen > maxLen) {
            throw new IllegalArgumentException("Minimum length (" + minLen + ") cannot exceed maximum length (" + maxLen + ")");
        }
        if (minLen == Integer.MIN_VALUE || minLen == Integer.MAX_VALUE ||
                maxLen == Integer.MIN_VALUE || maxLen == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Length values are too extreme");
        }
    }

    private void validateMultipleRangeInputs(int k, List<int[]> ranges) {
        if (ranges == null) {
            throw new NullPointerException("Ranges list cannot be null");
        }
        if (k <= 0) {
            throw new IllegalArgumentException("Advertisement block size k must be positive, got: " + k);
        }
        for (int i = 0; i < ranges.size(); i++) {
            int[] range = ranges.get(i);
            if (range == null) {
                throw new NullPointerException("Range at index " + i + " is null");
            }
            if (range.length != 2) {
                throw new IllegalArgumentException("Range at index " + i + " must have exactly 2 elements, got: " + range.length);
            }
            validateSingleRangeInputs(k, range[0], range[1]);
        }
    }

    public static long nChooseK(int n, int k) {
        if (k > n) return 0;
        if (k > n - k) k = n - k; // Take advantage of symmetry
        long result = 1;
        for (int i = 0; i < k; i++) {
            result *= (n - i);
            result /= (i + 1);
        }
        return result;
    }

    private long simple_sum(int k, int L) {
        long T = 0;
        for (int l=1; l<= Math.ceil(L/2.0); l++) {
            T += nChooseK(L+1-k*l, l);
        }

        return T;
    }

    public static void main(String[] args) {
        BroadcastPlaylistCounter counter = new BroadcastPlaylistCounter();

        System.out.println("k = 1:");
        System.out.println(counter.countPlaylistsInRange(1,2,2));
        System.out.println(counter.countPlaylistsInRange(1,3,3));
        System.out.println(counter.countPlaylistsInRange(1,4,4));
        System.out.println(counter.countPlaylistsInRange(1,5,5));
        System.out.println(counter.countPlaylistsInRange(1,6,6));
        System.out.println(counter.countPlaylistsInRange(1,7,7));
        System.out.println(counter.countPlaylistsInRange(1,8,8));
        System.out.println(counter.simple_sum(1,2));
        System.out.println(counter.simple_sum(1,3));
        System.out.println(counter.simple_sum(1,4));
        System.out.println(counter.simple_sum(1,5));
        System.out.println(counter.simple_sum(1,6));
        System.out.println(counter.simple_sum(1,7));
        System.out.println(counter.simple_sum(1,8));
        System.out.println("k = 2:");
        System.out.println(counter.countPlaylistsInRange(2,2,2));
        System.out.println(counter.countPlaylistsInRange(2,3,3));
        System.out.println(counter.countPlaylistsInRange(2,4,4));
        System.out.println(counter.countPlaylistsInRange(2,5,5));
        System.out.println(counter.countPlaylistsInRange(2,6,6));
        System.out.println(counter.countPlaylistsInRange(2,7,7));
        System.out.println(counter.countPlaylistsInRange(2,8,8));
        System.out.println(counter.simple_sum(2,2));
        System.out.println(counter.simple_sum(2,3));
        System.out.println(counter.simple_sum(2,4));
        System.out.println(counter.simple_sum(2,5));
        System.out.println(counter.simple_sum(2,6));
        System.out.println(counter.simple_sum(2,7));
        System.out.println(counter.simple_sum(2,8));
        System.out.println("k = 3:");
        System.out.println(counter.countPlaylistsInRange(3,2,2));
        System.out.println(counter.countPlaylistsInRange(3,3,3));
        System.out.println(counter.countPlaylistsInRange(3,4,4));
        System.out.println(counter.countPlaylistsInRange(3,5,5));
        System.out.println(counter.countPlaylistsInRange(3,6,6));
        System.out.println(counter.countPlaylistsInRange(3,7,7));
        System.out.println(counter.countPlaylistsInRange(3,8,8));
        System.out.println(counter.simple_sum(3,2));
        System.out.println(counter.simple_sum(3,3));
        System.out.println(counter.simple_sum(3,4));
        System.out.println(counter.simple_sum(3,5));
        System.out.println(counter.simple_sum(3,6));
        System.out.println(counter.simple_sum(3,7));
        System.out.println(counter.simple_sum(3,8));
        //System.out.println(counter.countPlaylistsInRange(1,Integer.MAX_VALUE/2,Integer.MAX_VALUE/2));
    }
}