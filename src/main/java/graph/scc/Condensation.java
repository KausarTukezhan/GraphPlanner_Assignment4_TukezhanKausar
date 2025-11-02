package graph.scc;

import graph.core.DirectedGraph;

import java.util.Objects;


public final class Condensation {

    private Condensation() {}

    /**
     * @param g         original directed graph
     * @param comp      component id for each vertex (0..compCount-1)
     * @param compCount number of components
     */
    public static DirectedGraph build(DirectedGraph g, int[] comp, int compCount) {
        Objects.requireNonNull(g, "graph");
        Objects.requireNonNull(comp, "comp");
        if (compCount < 0) throw new IllegalArgumentException("compCount < 0");
        if (comp.length != g.n()) {
            throw new IllegalArgumentException("comp.length (" + comp.length + ") != g.n() (" + g.n() + ")");
        }

        DirectedGraph dag = new DirectedGraph(compCount);
        boolean[][] seen = new boolean[compCount][compCount];

        for (var e : g.edges()) {
            int u = e.u, v = e.v;
            int a = comp[u];
            int b = comp[v];
            if (a < 0 || a >= compCount || b < 0 || b >= compCount) {
                throw new IllegalArgumentException("Component id out of range: a=" + a + ", b=" + b);
            }
            if (a == b) continue;

            if (!seen[a][b]) {
                dag.addEdge(a, b, e.w);
                seen[a][b] = true;
            }
        }
        return dag;
    }
}
