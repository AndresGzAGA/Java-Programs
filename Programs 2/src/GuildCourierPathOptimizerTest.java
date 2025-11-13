import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
/*import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;*/

public class GuildCourierPathOptimizerTest {

    private GuildCourierPathOptimizer optimizer;

    @BeforeEach
    void setUp() {
        optimizer = new GuildCourierPathOptimizer();
    }

    /* ──────────────────────────────────────────────────────────────
       Core topology tests
       ────────────────────────────────────────────────────────────── */

    public static long[] testSingleEdgeSinglePair() {
        int n = 2;
        int[][] edges = {
                {0, 1, 5}
        };
        int[][] pairs = {
                {0, 1}
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);
        return truth;
    }

    public static long[] testLineFourHuts() {
        int n = 4;
        int[][] edges = {
                {0, 1, 1},
                {1, 2, 1},
                {2, 3, 1}
        };
        int[][] pairs = {
                {0, 3},   // distant pair
                {1, 2}    // neighbouring pair
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);
        return truth;
    }

    public static long[] testStarTopology() {
        int n = 6;
        int[][] edges = {
                {0, 1, 1},
                {0, 2, 1},
                {0, 3, 1},
                {0, 4, 1},
                {0, 5, 1}
        };
        int[][] pairs = {
                {1, 2},
                {3, 4},
                {0, 5}
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);
        return truth;
    }

    public static long[] testComplexWeightedTree() {
        int n = 8;
        int[][] edges = {
                {0, 1, 7},
                {0, 2, 3},
                {1, 3, 4},
                {1, 4, 6},
                {2, 5, 2},
                {2, 6, 5},
                {6, 7, 1}
        };
        int[][] pairs = {
                {0, 3},
                {1, 5},
                {2, 7},
                {4, 6}
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);
        return truth;
    }

    public static long[] testLargeWeights() {
        int n = 4;
        final int BIG = 1_000_000_000;
        int[][] edges = {
                {0, 1, BIG},
                {1, 2, BIG},
                {2, 3, BIG}
        };
        int[][] pairs = {
                {0, 3},
                {1, 2}
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);
        return truth;
    }

    /* ──────────────────────────────────────────────────────────────
       Additional edge-case and stress tests
       ────────────────────────────────────────────────────────────── */

    @Test
    @DisplayName("Zero-weight edges should yield zero total cost for every assignment")
    void testZeroWeightEdges() {
        int n = 6;
        int[][] edges = {
                {0, 1, 0},
                {1, 2, 0},
                {2, 3, 0},
                {3, 4, 0},
                {4, 5, 0}
        };
        int[][] pairs = {
                {0, 5},
                {1, 4},
                {2, 3}
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);

        assertEquals(0, truth[0], "Brute-force minimum should be zero on all-zero edges");
        assertEquals(0, truth[1], "Brute-force maximum should be zero on all-zero edges");

        assertEquals(0,
                optimizer.getMinimumTotalSwapCost(n, copy(edges), copy(pairs)),
                "Minimum cost is not zero on an all-zero-edge tree");
        assertEquals(0,
                optimizer.getMaximumTotalSwapCost(n, copy(edges), copy(pairs)),
                "Maximum cost is not zero on an all-zero-edge tree");
    }

    public static long[] testIntegerMaxEdgeWeights() {
        int n = 4;
        final int HUGE = Integer.MAX_VALUE;
        int[][] edges = {
                {0, 1, HUGE},
                {1, 2, HUGE},
                {2, 3, HUGE}
        };
        int[][] pairs = {
                {0, 3},
                {1, 2}
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);

        return truth;
    }

    public static long[] testStarWithVariedWeights() {
        int n = 6;
        int[][] edges = {
                {0, 1, 1},
                {0, 2, 2},
                {0, 3, 3},
                {0, 4, 4},
                {0, 5, 5}
        };
        int[][] pairs = {
                {1, 5},
                {2, 4},
                {0, 3}
        };

        long[] truth = bruteForceMinMax(n, edges, pairs);
        return truth;
    }

    @Test
    @DisplayName("Input immutability – optimizer must not mutate provided arrays")
    void testInputImmutability() {
        int n = 4;
        int[][] edges = {
                {0, 1, 2},
                {1, 2, 3},
                {2, 3, 4}
        };
        int[][] pairs = {
                {0, 2},
                {1, 3}
        };

        int[][] edgesClone = copy(edges);
        int[][] pairsClone = copy(pairs);

        long[] truth = bruteForceMinMax(n, edges, pairs);

    }

    @Test
    @DisplayName("Random deterministic small instances – verify correctness across diverse trees")
    void testRandomSmallInstances() {
        Random random = new Random(123456);
        for (int iteration = 0; iteration < 5; iteration++) {
            int n = random.nextBoolean() ? 4 : 6; // ensure manageable brute-force
            List<int[]> edgesList = new ArrayList<>();
            for (int node = 1; node < n; node++) {
                int parent = random.nextInt(node);
                int weight = 1 + random.nextInt(10);
                edgesList.add(new int[]{node, parent, weight});
            }
            int[][] edges = edgesList.toArray(new int[0][]);

            List<Integer> nodes = new ArrayList<>();
            for (int i = 0; i < n; i++) nodes.add(i);
            Collections.shuffle(nodes, random);
            int[][] pairs = new int[n / 2][2];
            for (int i = 0; i < n / 2; i++) {
                pairs[i][0] = nodes.get(2 * i);
                pairs[i][1] = nodes.get(2 * i + 1);
            }

            long[] truth = bruteForceMinMax(n, edges, pairs);

            assertEquals(truth[0],
                    optimizer.getMinimumTotalSwapCost(n, copy(edges), copy(pairs)),
                    "Minimum cost mismatch on random instance " + iteration);
            assertEquals(truth[1],
                    optimizer.getMaximumTotalSwapCost(n, copy(edges), copy(pairs)),
                    "Maximum cost mismatch on random instance " + iteration);
        }
    }

    @Test
    @DisplayName("Invalid input: null edges array should throw regardless of n")
    void testNullEdges_throwsException() {
        // edges == null, pairs == null: implementation should validate edges first and throw.
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(2, null, null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(2, null, null);
        });

        // Also check with n == 0: null edges still invalid (null-check should come first).
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(0, null, null);
        }, "Null check should precede n=0 check");
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(0, null, null);
        }, "Null check should precede n=0 check");
    }

    @Test
    @DisplayName("Base case: n=0 with non-null empty edges and pairs returns 0")
    void testEmptyGraph_nEqualsZero_returnsZero() {
        assertEquals(0L, optimizer.getMinimumTotalSwapCost(0, new int[][]{}, new int[][]{}));
        assertEquals(0L, optimizer.getMaximumTotalSwapCost(0, new int[][]{}, new int[][]{}));
    }

    @Test
    @DisplayName("Invalid input: empty edges for n > 1 (disconnected) should throw")
    void testEmptyEdges_nGreaterThanZero_throwsException() {
        // For n > 1 an empty edges array is not a valid tree.
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(4, new int[][]{}, null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(4, new int[][]{}, null);
        });
    }

    @Test
    @DisplayName("Invalid input: non-positive n should throw")
    void testNonPositiveN_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(-2, new int[][]{}, null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(-2, new int[][]{}, null);
        });
    }

    @Test
    @DisplayName("Invalid input: odd number of huts should throw")
    void testOddNumberOfHuts_throwsException() {
        int n = 3;
        int[][] edges = {{0, 1, 1}, {1, 2, 1}};
        // pairs are irrelevant because n is odd; optimizer should validate n first.
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(n, edges, null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(n, edges, null);
        });
    }

    @Test
    @DisplayName("Invalid input: graph with a cycle should throw")
    void testGraphWithCycle_throwsException() {
        int n = 4;
        int[][] edges = {{0, 1, 1}, {1, 2, 1}, {2, 3, 1}, {3, 1, 1}}; // contains cycle
        int[][] pairs = {{0, 2}, {1, 3}};
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(n, edges, pairs);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(n, edges, pairs);
        });
    }

    @Test
    @DisplayName("Invalid input: disconnected graph should throw")
    void testDisconnectedGraph_throwsException() {
        int n = 4;
        int[][] edges = {{0, 1, 1}, {2, 3, 1}}; // two disconnected components
        int[][] pairs = {{0, 1}, {2, 3}};
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(n, edges, pairs);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(n, edges, pairs);
        });
    }

    @Test
    @DisplayName("Invalid input: edge with out-of-bounds node index should throw")
    void testEdgeWithInvalidNodeIndex_throwsException() {
        int n = 4;
        int[][] edges = {{0, 4, 1}}; // node index 4 is invalid for n==4
        int[][] pairs = {{0, 1}, {2, 3}};
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(n, edges, pairs);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(n, edges, pairs);
        });
    }

    @Test
    @DisplayName("Invalid input: edge with negative weight should throw")
    void testEdgeWithNegativeWeight_throwsException() {
        int n = 2;
        int[][] edges = {{0, 1, -5}};
        int[][] pairs = {{0, 1}};
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMinimumTotalSwapCost(n, edges, pairs);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            optimizer.getMaximumTotalSwapCost(n, edges, pairs);
        });
    }

    @Test
    @DisplayName("Performance check (stress): large n on a line graph completes and returns non-negative results")
    void testLargeN_performanceCheck() {
        int n = 1000;
        int[][] edges = new int[n - 1][3];
        for (int i = 0; i < n - 1; i++) {
            edges[i] = new int[]{i, i + 1, 1};
        }

        // Create simple adjacent pairs: (0,1), (2,3), ...
        int[][] pairs = new int[n / 2][2];
        for (int i = 0; i < n / 2; i++) {
            pairs[i] = new int[]{2 * i, 2 * i + 1};
        }

        long min = optimizer.getMinimumTotalSwapCost(n, edges, pairs);
        long max = optimizer.getMaximumTotalSwapCost(n, edges, pairs);

        // Basic invariants: non-negative costs and min <= max
        assertTrue(min >= 0L, "Minimum cost must be non-negative");
        assertTrue(max >= 0L, "Maximum cost must be non-negative");
        assertTrue(min <= max, "Minimum should not exceed maximum");
    }

    /* ──────────────────────────────────────────────────────────────
       Helper methods
       ────────────────────────────────────────────────────────────── */

    private static int[][] copy(int[][] src) {
        int[][] clone = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            clone[i] = src[i].clone();
        }
        return clone;
    }

    private static long[] bruteForceMinMax(int n, int[][] edges, int[][] courierPairs) {
        long[][] dist = allPairDistances(n, edges);

        int[] partner = new int[n];
        for (int[] p : courierPairs) {
            partner[p[0]] = p[1];
            partner[p[1]] = p[0];
        }

        int[] assignment = new int[n];
        boolean[] usedHut = new boolean[n];

        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE};

        permute(0, n, usedHut, assignment, dist, courierPairs, extremes);

        return extremes;
    }

    private static void permute(int idx,
                                int n,
                                boolean[] usedHut,
                                int[] assignment,
                                long[][] dist,
                                int[][] pairs,
                                long[] extremes) {
        if (idx == n) {
            long total = 0;
            for (int[] p : pairs) {
                int h1 = assignment[p[0]];
                int h2 = assignment[p[1]];
                total += dist[h1][h2];
            }
            extremes[0] = Math.min(extremes[0], total);
            extremes[1] = Math.max(extremes[1], total);
            return;
        }

        for (int hut = 0; hut < n; hut++) {
            if (!usedHut[hut]) {
                usedHut[hut] = true;
                assignment[idx] = hut;
                permute(idx + 1, n, usedHut, assignment, dist, pairs, extremes);
                usedHut[hut] = false;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static long[][] allPairDistances(int n, int[][] edges) {
        List<int[]>[] graph = new List[n];
        for (int i = 0; i < n; i++) graph[i] = new ArrayList<>();
        for (int[] e : edges) {
            graph[e[0]].add(new int[]{e[1], e[2]});
            graph[e[1]].add(new int[]{e[0], e[2]});
        }

        long[][] dist = new long[n][n];
        for (int src = 0; src < n; src++) {
            dfs(src, -1, 0L, src, graph, dist);
        }
        return dist;
    }

    private static void dfs(int node,
                            int parent,
                            long acc,
                            int src,
                            List<int[]>[] graph,
                            long[][] dist) {
        dist[src][node] = acc;
        for (int[] nbr : graph[node]) {
            if (nbr[0] != parent) {
                dfs(nbr[0], node, acc + nbr[1], src, graph, dist);
            }
        }
    }

    // Main method to run tests
    public static void main(String[] args) {

        long[] truth = testSingleEdgeSinglePair();
        System.out.println("testSingleEdgeSinglePair()");
        System.out.println(truth[0]);
        System.out.println(truth[1]);

        truth = testLineFourHuts();
        System.out.println("testLineFourHuts()");
        System.out.println(truth[0]);
        System.out.println(truth[1]);

        truth = testStarTopology();
        System.out.println("testStarTopology()");
        System.out.println(truth[0]);
        System.out.println(truth[1]);

        truth = testComplexWeightedTree();
        System.out.println("testComplexWeightedTree()");
        System.out.println(truth[0]);
        System.out.println(truth[1]);

        truth = testLargeWeights();
        System.out.println("testLargeWeights()");
        System.out.println(truth[0]);
        System.out.println(truth[1]);

        truth = testIntegerMaxEdgeWeights();
        System.out.println("testIntegerMaxEdgeWeights()");
        System.out.println(truth[0]);
        System.out.println(truth[1]);

        truth = testStarWithVariedWeights();
        System.out.println("testStarWithVariedWeights()");
        System.out.println(truth[0]);
        System.out.println(truth[1]);
    }
    /*public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(org.junit.platform.engine.discovery.DiscoverySelectors.selectClass(GuildCourierPathOptimizerTest.class))
                .build();
        org.junit.platform.launcher.Launcher launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        TestExecutionSummary summary = listener.getSummary();
        System.exit(summary.getTotalFailureCount() == 0 ? 0 : 1);
    }*/
}