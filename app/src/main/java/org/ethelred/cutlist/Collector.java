package org.ethelred.cutlist;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.SynchronousQueue;
import java.util.function.Consumer;

public class Collector implements Callable<Cutlist>, Consumer<Cutlist> {
    private final int iterations;
    private final BlockingQueue<Cutlist> queue;
    private Cutlist best;

    public Collector(int iterations) {
        this.iterations = iterations;
        this.queue = new ArrayBlockingQueue<>(iterations);
    }

    @Override
    public Cutlist call() {
        System.out.println("Starting Collector");
        for (var i = iterations; i > 0; i--) {
            try {
                var next = queue.take();
                if (best == null || next.cost() < best.cost()) {
                    best = next;
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("Collector awaiting " + i);
        }
        return best;
    }

    @Override
    public void accept(Cutlist cutlist) {
        try {
            queue.put(cutlist);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
