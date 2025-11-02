package graph.topo;

import graph.core.DirectedGraph;
import graph.metrics.MetricNames;
import graph.metrics.Metrics;

import java.util.*;

public final class TopologicalKahn {

    private TopologicalKahn() { }

    /**
     * сomputes topological order of a DAG
     * @throws IllegalStateException if the graph is not a DAG (cycle detected)
     */
    public static List<Integer> order(DirectedGraph dag, Metrics mx) {
        Objects.requireNonNull(dag, "dag");
        Objects.requireNonNull(mx, "metrics");

        final int n = dag.n();
        final int[] indeg = new int[n];

        for (int u = 0; u < n; u++) {
            for (var e : dag.outEdges(u)) {
                indeg[e.v]++;
            }
        }

        Deque<Integer> q = new ArrayDeque<>();
        for (int v = 0; v < n; v++) {
            if (indeg[v] == 0) {
                q.addLast(v);
                mx.inc(MetricNames.KAHN_PUSH);
            }
        }

        List<Integer> topo = new ArrayList<>(n);
        while (!q.isEmpty()) {
            int u = q.removeFirst();
            mx.inc(MetricNames.KAHN_POP);
            topo.add(u);

            for (var e : dag.outEdges(u)) {
                int v = e.v;
                if (--indeg[v] == 0) {
                    q.addLast(v);
                    mx.inc(MetricNames.KAHN_PUSH);
                }
            }
        }

        if (topo.size() != n) {
            throw new IllegalStateException("Not a DAG (cycle detected)");
        }
        return topo;
    }
}
