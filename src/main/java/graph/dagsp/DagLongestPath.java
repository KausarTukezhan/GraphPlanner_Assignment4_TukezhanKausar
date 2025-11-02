package graph.dagsp;

import graph.core.DirectedGraph;

import java.util.*;

/**
 * Critical (longest) path on a DAG via max-DP over a topological order.
 * Free-start model: best[u] = 0 initially (path of length 0 ending at u).
 */
public final class DagLongestPath {

    private final DirectedGraph dag;
    private final List<Integer> topo;

    private double[] best;
    private int[] parent;
    private boolean ran = false;

    public DagLongestPath(DirectedGraph dag, List<Integer> topoOrder) {
        this.dag = Objects.requireNonNull(dag, "dag");
        this.topo = Objects.requireNonNull(topoOrder, "topoOrder");
    }

    /** Runs max-DP; best[u] = maximum path weight ending at u. */
    public void run() {
        final int n = dag.n();
        best = new double[n];
        parent = new int[n];
        Arrays.fill(parent, -1);
        Arrays.fill(best, 0.0); // free-start model

        for (int u : topo) {
            for (var e : dag.outEdges(u)) {
                int v = e.v;
                double cand = best[u] + e.w;
                if (cand > best[v]) {
                    best[v] = cand;
                    parent[v] = u;
                }
            }
        }
        ran = true;
    }

    /** Length of the critical path (max over all endpoints). */
    public double length() {
        ensureRan();
        if (best.length == 0) return 0.0;
        double ans = best[0];
        for (int i = 1; i < best.length; i++) {
            if (best[i] > ans) ans = best[i];
        }
        return ans;
    }

    /** Reconstruct one critical path achieving length(). */
    public List<Integer> path() {
        ensureRan();
        if (best.length == 0) return List.of();

        int end = 0;
        for (int i = 1; i < best.length; i++) {
            if (best[i] > best[end]) end = i;
        }
        Deque<Integer> st = new ArrayDeque<>();
        for (int x = end; x != -1; x = parent[x]) st.push(x);
        return new ArrayList<>(st);
    }

    public double[] scores() {
        ensureRan();
        return best.clone();
    }

    private void ensureRan() {
        if (!ran) throw new IllegalStateException("Call run() before querying length/path");
    }
}

