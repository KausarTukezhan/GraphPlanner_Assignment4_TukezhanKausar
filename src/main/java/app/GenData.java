package app;

import io.DataGenerator;

public final class GenData {
    public static void main(String[] args) throws Exception {
        // small
        DataGenerator.save(DataGenerator.randomCyclic(8, 0.25, 1, 5, 2), "data/small_01_cycle.json");
        DataGenerator.save(DataGenerator.randomDAG(7, 0.30, 1, 5),       "data/small_02_dag.json");
        DataGenerator.save(DataGenerator.randomCyclic(10,0.35, 1, 5, 1), "data/small_03_mix.json");

        // medium
        DataGenerator.save(DataGenerator.randomCyclic(14,0.25, 1, 7, 3), "data/medium_01_mix.json");
        DataGenerator.save(DataGenerator.randomCyclic(16,0.35, 1, 7, 3), "data/medium_02_mix.json");
        DataGenerator.save(DataGenerator.randomDAG(18, 0.28, 1, 7),      "data/medium_03_dag.json");

        // large
        DataGenerator.save(DataGenerator.randomDAG(30, 0.25, 1, 10),     "data/large_01_perf.json");
        DataGenerator.save(DataGenerator.randomCyclic(36,0.20, 1,10, 5), "data/large_02_perf.json");
        DataGenerator.save(DataGenerator.randomCyclic(42,0.30, 1,10, 6), "data/large_03_scc.json");

        System.out.println("Datasets generated into /data");
    }
}
