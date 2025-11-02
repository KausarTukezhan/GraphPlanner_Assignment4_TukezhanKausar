package app;

import graph.core.DirectedGraph;
import graph.core.GraphIO;

import graph.dagsp.DagLongestPath;
import graph.dagsp.DagShortestPaths;

import graph.metrics.MetricSet;
import graph.metrics.Metrics;
import graph.metrics.Timer;

import graph.scc.Condensation;
import graph.scc.TarjanSCC;

import graph.topo.TopologicalKahn;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

public final class App {
    private static int edgeCount(DirectedGraph gr) {
        int cnt = 0;
        for (var __ : gr.edges()) cnt++;
        return cnt;
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java -jar <jar>.jar --input data/small_01_cycle.json --source 0");
            return;
        }

        String input = null;
        int source = 0;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--input"  -> input  = args[++i];
                case "--source" -> source = Integer.parseInt(args[++i]);
                default -> {}
            }
        }

        DirectedGraph g = GraphIO.readJson(input);
        Metrics mx = new MetricSet();
        Timer tSCC = new Timer();
        tSCC.start();
        TarjanSCC tarjan = new TarjanSCC(g, mx);
        var comps = tarjan.run();
        int[] comp = tarjan.componentOf();
        long nsSCC = tSCC.stop();

        System.out.println("SCC count = " + comps.size());
        for (int i = 0; i < comps.size(); i++) {
            System.out.println("SCC[" + i + "] size=" + comps.get(i).size() + " -> " + comps.get(i));
        }

        DirectedGraph dag = Condensation.build(g, comp, comps.size());

        Timer tTopo = new Timer();
        tTopo.start();
        List<Integer> topo = TopologicalKahn.order(dag, mx);
        long nsTopo = tTopo.stop();

        System.out.println("Topological order (components): " + topo);

        System.out.print("Derived task order: [");
        boolean firstTask = true;
        for (int c : topo) {
            for (int v = 0; v < comp.length; v++) {
                if (comp[v] == c) {
                    if (!firstTask) System.out.print(", ");
                    System.out.print(v);
                    firstTask = false;
                }
            }
        }
        System.out.println("]");

        int sComp = comp[source];
        Timer tSP = new Timer();
        tSP.start();
        DagShortestPaths sp = new DagShortestPaths(dag, topo, mx);
        sp.from(sComp);
        long nsSP = tSP.stop();

        for (int c = 0; c < dag.n(); c++) {
            System.out.println("dist[comp=" + c + "] = " + sp.distTo(c) + "  path=" + sp.pathTo(c));
        }

        Timer tLP = new Timer();
        tLP.start();
        DagLongestPath lp = new DagLongestPath(dag, topo);
        lp.run();
        long nsLP = tLP.stop();

        System.out.println("Critical path length = " + lp.length());
        System.out.println("Critical path comps  = " + lp.path());
        System.out.println("METRICS: dfs.visits=" + mx.get("dfs.visits")
                + ", dfs.edges=" + mx.get("dfs.edges")
                + ", kahn.push=" + mx.get("kahn.push")
                + ", kahn.pop=" + mx.get("kahn.pop")
                + ", dag.relax=" + mx.get("dag.relax"));

        System.out.printf("TIMINGS(ms): SCC=%.3f, Topo=%.3f, SP=%.3f, Longest=%.3f%n",
                nsSCC / 1_000_000.0, nsTopo / 1_000_000.0, nsSP / 1_000_000.0, nsLP / 1_000_000.0);

        int n = g.n();
        int m = edgeCount(g);
        int nDag = dag.n();
        int mDag = edgeCount(dag);

        boolean cyclic = false;
        for (var cl : comps) {
            if (cl.size() > 1) { cyclic = true; break; }
        }

        File inputFile = new File(input);
        File mdDir = inputFile.getParentFile();
        if (mdDir != null && !mdDir.exists()) mdDir.mkdirs();

        File md = new File(mdDir, "results.md");
        boolean needHeader = !md.exists() || md.length() == 0;

        try (PrintWriter out = new PrintWriter(new FileWriter(md, true))) {
            if (needHeader) {
                out.println("# Experiment Results");
                out.println();
                out.println("| Dataset | n | m | SCCs | Cyclic? | n' (cond.) | m' (cond.) | t_SCC (ms) | t_Topo (ms) | t_SP (ms) | t_Longest (ms) | dfs.visits | dfs.edges | kahn.push | kahn.pop | dag.relax |");
                out.println("|---|---:|---:|---:|:---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|");
            }
            out.printf("| %s | %d | %d | %d | %s | %d | %d | %.3f | %.3f | %.3f | %.3f | %d | %d | %d | %d | %d |%n",
                    input,
                    n, m, comps.size(), (cyclic ? "✓" : "✗"),
                    nDag, mDag,
                    nsSCC / 1_000_000.0, nsTopo / 1_000_000.0, nsSP / 1_000_000.0, nsLP / 1_000_000.0,
                    mx.get("dfs.visits"), mx.get("dfs.edges"),
                    mx.get("kahn.push"), mx.get("kahn.pop"), mx.get("dag.relax"));
        }

        System.out.println("✅ Results appended to: " + md.getAbsolutePath());
    }
}
