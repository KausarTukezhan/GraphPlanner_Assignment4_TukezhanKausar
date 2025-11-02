package graph.metrics;

public interface Metrics {
    void inc(String key);
    void add(String key, long delta);
    long get(String key);

    void reset();
}
