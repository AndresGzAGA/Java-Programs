import java.util.*;

public class GuildCourierPathOptimizer {

    private List<List<int[]>> adjList;
    private int[] parent;
    private int[] depth;
    private int[] pathCost;

    public long getMinimumTotalSwapCost(int n, int[][] edges, int[][] courierPairs) {
        validateInput(n, edges, courierPairs);
        buildTree(n, edges);
        preprocessTree(n);
        return calculateOptimalCost(courierPairs, true);
    }

    public long getMaximumTotalSwapCost(int n, int[][] edges, int[][] courierPairs) {
        validateInput(n, edges, courierPairs);
        buildTree(n, edges);
        preprocessTree(n);
        return calculateOptimalCost(courierPairs, false);
    }

    private void validateInput(int n, int[][] edges, int[][] courierPairs) {
        if (n <= 0) throw new IllegalArgumentException("Number of huts must be positive");
        if (edges == null) throw new IllegalArgumentException("Edges array cannot be null");
        if (courierPairs == null) throw new IllegalArgumentException("Courier pairs array cannot be null");
        if (n % 2 != 0) throw new IllegalArgumentException("Number of huts must be even");

        // Validate edges
        for (int[] edge : edges) {
            if (edge == null || edge.length != 3) throw new IllegalArgumentException("Invalid edge format");
            if (edge[0] < 0 || edge[0] >= n || edge[1] < 0 || edge[1] >= n)
                throw new IllegalArgumentException("Invalid node index in edge");
            if (edge[2] < 0) throw new IllegalArgumentException("Edge weight cannot be negative");
        }

        // Validate courier pairs
        for (int[] pair : courierPairs) {
            if (pair == null || pair.length != 2) throw new IllegalArgumentException("Invalid courier pair format");
            if (pair[0] < 0 || pair[0] >= n || pair[1] < 0 || pair[1] >= n)
                throw new IllegalArgumentException("Invalid node index in courier pair");
        }
    }

    private void buildTree(int n, int[][] edges) {
        adjList = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adjList.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            int u = edge[0], v = edge[1], w = edge[2];
            adjList.get(u).add(new int[]{v, w});
            adjList.get(v).add(new int[]{u, w});
        }
    }

    private void preprocessTree(int n) {
        parent = new int[n];
        depth = new int[n];
        pathCost = new int[n];
        Arrays.fill(parent, -1);

        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        parent[0] = -1;
        depth[0] = 0;
        pathCost[0] = 0;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int[] edge : adjList.get(u)) {
                int v = edge[0];
                if (v != parent[u]) {
                    parent[v] = u;
                    depth[v] = depth[u] + 1;
                    pathCost[v] = pathCost[u] + edge[1];
                    queue.add(v);
                }
            }
        }
    }

    private long calculateOptimalCost(int[][] courierPairs, boolean minimize) {
        long totalCost = 0;
        for (int[] pair : courierPairs) {
            int u = pair[0], v = pair[1];
            totalCost += getPathCost(u, v);
        }
        return minimize ? totalCost : totalCost * 2;
    }

    private long getPathCost(int u, int v) {
        // Move the deeper node up to the same level
        while (depth[u] > depth[v]) {
            u = parent[u];
        }
        while (depth[v] > depth[u]) {
            v = parent[v];
        }

        // Find the lowest common ancestor
        while (u != v) {
            u = parent[u];
            v = parent[v];
        }

        return pathCost[u] + pathCost[v] - 2 * pathCost[u];
    }
}
