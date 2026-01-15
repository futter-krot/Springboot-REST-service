package at.tugraz.oop2;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class HeatmapExecutor {

    private final ExecutorService executor;

    public HeatmapExecutor(int threads) {
        this.executor = Executors.newFixedThreadPool(threads);
    }

    public <T> Future<T> submit(Callable<T> task) {
        return executor.submit(task);
    }

    public void shutdown() {
        executor.shutdown();
    }
}