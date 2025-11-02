package graph.scc;

import graph.core.DirectedGraph;
import graph.metrics.MetricSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TarjanSCCTest {

    @Test
    void twoSCCs_linked() {
        DirectedGraph g = new DirectedGraph(4);
        g.addEdge(0,1,1); g.addEdge(1,0,1);
        g.addEdge(2,3,1); g.addEdge(3,2,1);
        g.addEdge(1,2,5);

        var tarjan = new TarjanSCC(g, new MetricSet());
        var scc = tarjan.run();

        assertEquals(2, scc.size());
        assertEquals(4, scc.get(0).size() + scc.get(1).size());
    }
}
