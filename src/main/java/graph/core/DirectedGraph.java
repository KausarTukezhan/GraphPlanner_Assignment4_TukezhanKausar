package graph.core;

import java.util.*;

public class DirectedGraph {

    public static final class Edge {
        public final int u, v;
        public final double w;
        public Edge(int u, int v, double w) { this.u = u; this.v = v; this.w = w; }
        @Override public String toString() { return "(" + u + "->" + v + ", w=" + w + ")"; }
    }

    private final int n;
    private final List<List<Edge>> adj;
    private int m = 0;

    public DirectedGraph(int n) {
        if (n < 0) throw new IllegalArgumentException("n < 0");
        this.n = n;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    /** number of vertices */
    public int n() { return n; }

    /** number of edges */
    public int m() { return m; }

    /**immutable view of outgoing edges of u*/
    public List<Edge> outEdges(int u) {
        checkVertex(u);
        return Collections.unmodifiableList(adj.get(u));
    }

    public void addEdge(int u, int v, double w) {
        checkVertex(u);
        checkVertex(v);
        if (!Double.isFinite(w) || w < 0.0)
            throw new IllegalArgumentException("weight must be finite and >= 0");
        adj.get(u).add(new Edge(u, v, w));
        m++;
    }

    public Iterable<Edge> edges() {
        return () -> new Iterator<>() {
            private int u = 0, idx = 0;
            private void advance() {
                while (u < n && idx >= adj.get(u).size()) { u++; idx = 0; }
            }
            { advance(); }
            @Override public boolean hasNext() { return u < n; }
            @Override public Edge next() {
                if (!hasNext()) throw new NoSuchElementException();
                Edge e = adj.get(u).get(idx++);
                advance();
                return e;
            }
        };
    }

    private void checkVertex(int v) {
        if (v < 0 || v >= n) throw new IllegalArgumentException("vertex out of range: " + v);
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("DirectedGraph{n=").append(n).append(", m=").append(m).append("}\n");
        for (int u = 0; u < n; u++) {
            sb.append(u).append(": ");
            List<Edge> list = adj.get(u);
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(list.get(i).toString());
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}

