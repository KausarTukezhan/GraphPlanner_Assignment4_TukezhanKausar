package io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import graph.core.DirectedGraph;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class DataGenerator {

    private static final Random R = new Random(42);

    private DataGenerator() { }

    public static void save(DirectedGraph g, String path) throws IOException {
        if (g == null) throw new IllegalArgumentException("graph is null");
        if (path == null || path.isBlank()) throw new IllegalArgumentException("path is empty");

        File f = new File(path);
        File dir = f.getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();

        ObjectMapper m = new ObjectMapper();
        ObjectNode root = m.createObjectNode();
        root.put("n", g.n());
        ArrayNode arr = m.createArrayNode();

        for (var e : g.edges()) {
            ObjectNode o = m.createObjectNode();
            o.put("u", e.u);
            o.put("v", e.v);
            o.put("w", e.w);
            arr.add(o);
        }
        root.set("edges", arr);
        m.writerWithDefaultPrettyPrinter().writeValue(f, root);
    }

    public static DirectedGraph randomDAG(int n, double density, double wMin, double wMax) {
        if (n < 0) throw new IllegalArgumentException("n < 0");
        if (!(density > 0.0 && density <= 1.0)) throw new IllegalArgumentException("density must be in (0,1]");
        if (!Double.isFinite(wMin) || !Double.isFinite(wMax) || wMin < 0 || wMin > wMax)
            throw new IllegalArgumentException("weights must be finite, wMin>=0 and wMin<=wMax");

        DirectedGraph g = new DirectedGraph(n);
        List<Integer> order = new ArrayList<>(n);
        for (int i = 0; i < n; i++) order.add(i);
        Collections.shuffle(order, R);

        for (int i = 0; i < n; i++) {
            int ui = order.get(i);
            for (int j = i + 1; j < n; j++) {
                if (R.nextDouble() < density) {
                    int vj = order.get(j);
                    double w = wMin + R.nextDouble() * (wMax - wMin);
                    g.addEdge(ui, vj, w);
                }
            }
        }
        return g;
    }

    public static DirectedGraph randomCyclic(int n, double density, double wMin, double wMax, int extraCycles) {
        if (extraCycles < 0) throw new IllegalArgumentException("extraCycles < 0");
        DirectedGraph g = randomDAG(n, density, wMin, wMax);

        for (int k = 0; k < extraCycles; k++) {
            int a = R.nextInt(Math.max(n, 1));
            int b = R.nextInt(Math.max(n, 1));
            if (n == 0) break;
            if (a == b) b = (b + 1) % n;

            int u = Math.max(a, b); // back-edge to create a potential cycle
            int v = Math.min(a, b);
            double w = wMin + R.nextDouble() * (wMax - wMin);
            g.addEdge(u, v, w);
        }
        return g;
    }
}
