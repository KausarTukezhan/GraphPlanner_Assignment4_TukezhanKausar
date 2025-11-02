package graph.metrics;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MetricSet implements Metrics {

    private final Map<String, Long> map = new ConcurrentHashMap<>();

    @Override
    public void inc(String key) {
        if (key == null) return;
        map.merge(key, 1L, Long::sum);
    }

    @Override
    public void add(String key, long delta) {
        if (key == null) return;
        map.merge(key, delta, Long::sum);
    }

    @Override
    public long get(String key) {
        if (key == null) return 0L;
        return map.getOrDefault(key, 0L);
    }

    @Override
    public void reset() {
        map.clear();
    }
}

