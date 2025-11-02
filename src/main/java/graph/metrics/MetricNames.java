package graph.metrics;

public final class MetricNames {
    private MetricNames() { /* constants only */ }

    // SCC (DFS-based)
    public static final String DFS_VISITS = "dfs.visits";
    public static final String DFS_EDGES  = "dfs.edges";

    // Topological sort (Kahn)
    public static final String KAHN_PUSH  = "kahn.push";
    public static final String KAHN_POP   = "kahn.pop";

    // DAG shortest paths
    public static final String RELAX      = "dag.relax";
}
