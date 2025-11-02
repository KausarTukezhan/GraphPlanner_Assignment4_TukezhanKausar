package graph.dagsp;

import graph.core.DirectedGraph;
import graph.metrics.MetricSet;
import graph.topo.TopologicalKahn;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DagPathsTest {
    @Test
    void shortestAndCritical() {
        DirectedGraph g = new DirectedGraph(5);
        g.addEdge(0,1,2); g.addEdge(0,2,1);
        g.addEdge(2,1,1); g.addEdge(1,3,1);
        g.addEdge(2,3,5); g.addEdge(3,4,1);

        var topo = TopologicalKahn.order(g, new MetricSet());

        DagShortestPaths sp = new DagShortestPaths(g, topo, new MetricSet());
        sp.from(0);
        assertEquals(3.0, sp.distTo(3), 1e-9);

        var p = sp.pathTo(3);
        assertTrue(
                p.equals(java.util.List.of(0,1,3)) ||
                        p.equals(java.util.List.of(0,2,1,3)),
                "Expected one of shortest paths [0,1,3] or [0,2,1,3], got " + p
        );

        DagLongestPath lp = new DagLongestPath(g, topo);
        lp.run();
        assertTrue(lp.length() >= 7.0);
        assertEquals(4, lp.path().get(lp.path().size() - 1));
    }

}
