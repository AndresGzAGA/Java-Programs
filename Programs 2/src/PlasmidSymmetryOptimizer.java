import java.util.ArrayList;
import java.util.List;

public class PlasmidSymmetryOptimizer {

    public List<Integer> getMaxSymmetricLengths(String inventory, List<Integer> symmetries) {
        if (symmetries == null) throw new IllegalArgumentException("null symmetries");
        for (Integer k : symmetries) if (k == null || k < 0) throw new IllegalArgumentException("invalid k");

        int[] c = count(inventory);
        int N = c[0] + c[1] + c[2] + c[3];
        int max = Math.max(Math.max(c[0], c[1]), Math.max(c[2], c[3]));

        int[] S = new int[max + 1];
        for (int L = 1; L <= max; L++) S[L] = c[0] / L + c[1] / L + c[2] / L + c[3] / L;

        List<Integer> out = new ArrayList<>(symmetries.size());
        for (int k : symmetries) {
            if (N == 0) { out.add(0); continue; }
            if (k == 0) { out.add(N); continue; }
            int best = 0;
            for (int L = 1; L <= max; L++) {
                int s = S[L];
                if (s == 0) break;
                int p = largestDivisorLE(k, s);
                if (p > 0) {
                    int cand = L * p;
                    if (cand > best) best = cand;
                }
            }
            out.add(best);
        }
        return out;
    }

    private static int[] count(String inv) {
        int[] c = new int[4];
        if (inv == null) return c;
        for (int i = 0; i < inv.length(); i++) {
            switch (inv.charAt(i)) {
                case 'A': c[0]++; break;
                case 'C': c[1]++; break;
                case 'G': c[2]++; break;
                case 'T': c[3]++; break;
                default: throw new IllegalArgumentException("invalid nucleotide");
            }
        }
        return c;
    }

    private static int largestDivisorLE(int k, int limit) {
        // If d is the smallest divisor, then k/d is the largest divisor of k
        if (k <= limit) {
            return k;
        }
        int best = 0, r = (int) Math.sqrt(k);
        for (int i = 2; i <= r; i++) if (k % i == 0) {
            int d1 = i, d2 = k / i;
            if (d1 <= limit && d1 > best) best = d1;
            if (d2 <= limit && d2 > best) {best = d2; break;};
        }
        return Math.max(1,best);
    }
}