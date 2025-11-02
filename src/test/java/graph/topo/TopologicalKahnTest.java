package graph.topo;

import graph.core.DirectedGraph;
import graph.metrics.MetricSet;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TopologicalKahnTest {

    @Test
    void simpleChain() {
        DirectedGraph g = new DirectedGraph(3);
        g.addEdge(0,1,1); g.addEdge(1,2,1);
        var order = TopologicalKahn.order(g, new MetricSet());
        assertEquals(List.of(0,1,2), order);
    }

    @Test
    void forkJoins_validOrder() {
        DirectedGraph g = new DirectedGraph(4);
        // 0 -> 2, 1 -> 2, 2 -> 3
        g.addEdge(0,2,1); g.addEdge(1,2,1); g.addEdge(2,3,1);
        var order = TopologicalKahn.order(g, new MetricSet());
        assertTrue(order.indexOf(0) < order.indexOf(2));
        assertTrue(order.indexOf(1) < order.indexOf(2));
        assertTrue(order.indexOf(2) < order.indexOf(3));
    }
}

