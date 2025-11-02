package graph.dagsp;

import graph.core.DirectedGraph;
import graph.metrics.MetricNames;
import graph.metrics.Metrics;

import java.util.*;

/**
 * Single-source shortest paths on a DAG via DP over a given topological order.
 * Weight model: non-negative finite edge weights (per assignment).
 */
public final class DagShortestPaths {

    private final DirectedGraph dag;
    private final Metrics mx;
    private final List<Integer> topo;

    private double[] dist;
    private int[] parent;

    public DagShortestPaths(DirectedGraph dag, List<Integer> topoOrder, Metrics metrics) {
        this.dag = Objects.requireNonNull(dag, "dag");
        this.topo = Objects.requireNonNull(topoOrder, "topoOrder");
        this.mx = Objects.requireNonNull(metrics, "metrics");
    }

    /** Compute distances from source component s (0..n-1). */
    public void from(int s) {
        final int n = dag.n();
        if (s < 0 || s >= n) {
            throw new IllegalArgumentException("source out of range: " + s);
        }

        dist = new double[n];
        parent = new int[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        dist[s] = 0.0;

        // DP over topological order
        for (int u : topo) {
            if (dist[u] == Double.POSITIVE_INFINITY) continue; // unreachable so far
            for (var e : dag.outEdges(u)) {
                int v = e.v;
                double nd = dist[u] + e.w;
                if (nd < dist[v]) {
                    dist[v] = nd;
                    parent[v] = u;
                    mx.inc(MetricNames.RELAX); // count successful relaxations
                }
            }
        }
    }

    /** Shortest distance to v (Double.POSITIVE_INFINITY if unreachable). */
    public double distTo(int v) {
        if (dist == null) throw new IllegalStateException("Call from(s) before querying distances");
        return dist[v];
    }

    /** Reconstruct one optimal path to v (inclusive). Empty list if unreachable. */
    public List<Integer> pathTo(int v) {
        if (dist == null) throw new IllegalStateException("Call from(s) before querying paths");
        if (v < 0 || v >= dag.n()) throw new IllegalArgumentException("vertex out of range: " + v);
        if (dist[v] == Double.POSITIVE_INFINITY) return List.of();
        Deque<Integer> st = new ArrayDeque<>();
        for (int x = v; x != -1; x = parent[x]) st.push(x);
        return new ArrayList<>(st);
    }

    /** Expose arrays for tests/analysis if нужно. */
    public double[] distances() { return dist == null ? null : dist.clone(); }
    public int[] parents() { return parent == null ? null : parent.clone(); }
}
