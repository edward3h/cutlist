package org.ethelred.cutlist;

import java.util.Random;
import java.util.function.Consumer;

public class Completer implements Runnable {
    private final Random random;
    private final long id;
    private Cutlist cutlist;
    private final Consumer<Cutlist> collector;

    public Completer(long id, Cutlist cutlist, Consumer<Cutlist> collector) {
        this.random = new Random(id);
        this.id = id;
        this.cutlist = cutlist;
        this.collector = collector;
    }

    @Override
    public void run() {
        while ( !cutlist.complete()) {
            var stepChoice = cutlist.nextSteps();
            var index = random.nextInt(stepChoice.size());
            var step = stepChoice.get(index);
            cutlist = step.perform(cutlist);
        }
        collector.accept(cutlist);
    }
}
