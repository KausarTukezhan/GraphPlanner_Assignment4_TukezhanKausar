package graph.scc;

import graph.core.DirectedGraph;
import graph.metrics.MetricNames;
import graph.metrics.Metrics;
import graph.metrics.Timer;

import java.util.*;

public final class TarjanSCC {

    private final DirectedGraph g;
    private final Metrics mx;

    private int time = 0;
    private final int[] idx;   // discovery time (or -1 if unvisited)
    private final int[] low;   // low-link values
    private final int[] comp;  // component id for each vertex (filled at pop time)
    private final boolean[] on; // on stack?
    private final Deque<Integer> st = new ArrayDeque<>();
    private final List<List<Integer>> comps = new ArrayList<>();

    public TarjanSCC(DirectedGraph g, Metrics metrics) {
        this.g = Objects.requireNonNull(g, "graph");
        this.mx = Objects.requireNonNull(metrics, "metrics");
        int n = g.n();
        this.idx = new int[n];
        this.low = new int[n];
        this.comp = new int[n];
        this.on  = new boolean[n];
        Arrays.fill(idx, -1);
        Arrays.fill(comp, -1);
    }

    /** сomputes SCC decomposition */
    public List<List<Integer>> run() {
        Timer t = new Timer();
        t.start();
        for (int v = 0; v < g.n(); v++) {
            if (idx[v] == -1) dfs(v);
        }
        t.stop();
        return comps;
    }

    private void dfs(int v) {
        idx[v] = low[v] = time++;
        st.push(v);
        on[v] = true;
        mx.inc(MetricNames.DFS_VISITS);

        for (var e : g.outEdges(v)) {
            int w = e.v;
            mx.inc(MetricNames.DFS_EDGES);
            if (idx[w] == -1) {
                dfs(w);
                low[v] = Math.min(low[v], low[w]);
            } else if (on[w]) {
                low[v] = Math.min(low[v], idx[w]);
            }
        }

        if (low[v] == idx[v]) {
            List<Integer> cur = new ArrayList<>();
            while (true) {
                int x = st.pop();
                on[x] = false;
                comp[x] = comps.size();
                cur.add(x);
                if (x == v) break;
            }
            comps.add(cur);
        }
    }

    public int[] componentOf() { return comp; }

    public List<List<Integer>> components() { return comps; }
}
