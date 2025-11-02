package graph.metrics;

public final class Timer {
    private long startedAt = -1L;
    private long elapsed   =  0L;

    public void start() {
        startedAt = System.nanoTime();
    }

    public long stop() {
        if (startedAt < 0) return 0L;
        elapsed = System.nanoTime() - startedAt;
        startedAt = -1L;
        return elapsed;
    }

    public long elapsedNanos() {
        return elapsed;
    }

    /** сonvenience in milliseconds (double) */
    public double elapsedMillis() {
        return elapsed / 1_000_000.0;
    }
}

