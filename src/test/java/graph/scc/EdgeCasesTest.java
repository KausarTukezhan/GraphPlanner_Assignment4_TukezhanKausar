package graph.scc;

import graph.core.DirectedGraph;
import graph.metrics.MetricSet;
import graph.topo.TopologicalKahn;
import graph.dagsp.DagShortestPaths;
import graph.dagsp.DagLongestPath;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EdgeCasesTest {

    @Test
    void singleNode_noEdges() {
        DirectedGraph g = new DirectedGraph(1);
        var mx = new MetricSet();
        var tarjan = new TarjanSCC(g, mx);
        var scc = tarjan.run();
        assertEquals(1, scc.size());

        int[] comp = tarjan.componentOf();
        var dag = Condensation.build(g, comp, scc.size());

        var topo = TopologicalKahn.order(dag, mx);
        assertEquals(List.of(0), topo);

        var sp = new DagShortestPaths(dag, topo, mx);
        sp.from(0);
        assertEquals(0.0, sp.distTo(0), 1e-9);
        assertEquals(List.of(0), sp.pathTo(0));

        var lp = new DagLongestPath(dag, topo);
        lp.run();
        assertEquals(0.0, lp.length(), 1e-9);
        assertEquals(List.of(0), lp.path());
    }

    @Test
    void multipleSCCs_withBridge() {
        DirectedGraph g = new DirectedGraph(5);
        g.addEdge(0,1,1); g.addEdge(1,0,1);
        g.addEdge(2,3,1); g.addEdge(3,2,1);
        g.addEdge(1,2,2); // A -> B

        var mx = new MetricSet();
        var tarjan = new TarjanSCC(g, mx);
        var comps = tarjan.run();
        int[] comp = tarjan.componentOf();
        assertEquals(3, comps.size());

        var dag = Condensation.build(g, comp, comps.size());
        var topo = TopologicalKahn.order(dag, mx);

        int cA = comp[0], cB = comp[2];
        assertTrue(topo.indexOf(cA) < topo.indexOf(cB));
    }
}
