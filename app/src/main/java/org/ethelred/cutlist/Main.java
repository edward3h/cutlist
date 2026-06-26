package org.ethelred.cutlist;

import picocli.CommandLine;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.ethelred.cutlist.Lengths.count;

@CommandLine.Command(name = "cutlist", mixinStandardHelpOptions = true)
public class Main implements Runnable {

    public static void main(String[] args) {
        new CommandLine(new Main()).execute(args);
    }

//    @CommandLine.Option(names = {"--proportion", "-p"}, defaultValue = "0.1")
//    double proportion;

    int iterations = 10000000;

    Set<Cutlist> seen = Collections.newSetFromMap(new ConcurrentHashMap<>());
//    Random random = new Random();

    AtomicInteger bestCost = new AtomicInteger(Integer.MAX_VALUE);

    @Override
    public void run() {
        var initial = startingList();
//        var r = runStage(initial);
//        var r = randomIterations(initial);
        var r = cutClosest(initial);
        r.ifPresentOrElse(
                this::printResult,
                () -> System.out.println("No result found")
        );
    }

    static Comparator<Step> resultOrder = Comparator.comparing(step -> switch (step) {
        case BuyStock _ -> "";
        case Cut cut -> cut.stock().label();
    });

    private void printResult(Cutlist cutlist) {
        System.out.printf("Cost %d%n", cutlist.cost());
        cutlist.steps().stream()
                .sorted(resultOrder)
                .forEach(step -> {
                    switch (step) {
                        case BuyStock b -> System.out.printf("Buy %s%n", b.length());
                        case Cut c -> System.out.printf("Cut part %s from stock %s%n", c.part(), c.stock());
                    }
                });
    }
    private Optional<Cutlist> runStage(Cutlist cutlist) {
        if (cutlist.complete()) {
            int cost = cutlist.cost();
            bestCost.accumulateAndGet(cost, Math::min);
            System.out.printf("complete %d%n", cost);
            return Optional.of(cutlist);
        }
        try (var scope = new StructuredTaskScope<Optional<Cutlist>>()) {
            var subtasks = cutlist.nextSteps().stream().mapMulti((Step step, Consumer<StructuredTaskScope.Subtask<Optional<Cutlist>>> c) -> {
                var nextCutlist = step.perform(cutlist);
                if (seen.add(nextCutlist) && nextCutlist.cost() < bestCost.get()) {
//                    System.out.printf("reqd %d%n", nextCutlist.requiredParts().count());
                    c.accept(scope.fork(() -> runStage(nextCutlist)));
                }
            }).toList();
            scope.join();
            return subtasks.stream()
                    .flatMap(x -> x.get().stream())
                    .filter(Cutlist::complete)
                    .min(Comparator.comparing(Cutlist::cost));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private Optional<Cutlist> randomIterations(Cutlist cutlist) {
        try (var scope = new StructuredTaskScope<Cutlist>()) {
            var subtasks = new ArrayList<StructuredTaskScope.Subtask<Cutlist>>();
            for (var i = 0; i < iterations; i++) {
                subtasks.add(scope.fork(() -> runToCompletionRandom(cutlist)));
            }
            try {
                scope.joinUntil(Instant.now().plus(1, ChronoUnit.MINUTES));
            } catch (TimeoutException e) {
                scope.shutdown();
            }
            scope.join();
            return subtasks.stream()
                    .filter(s -> s.state() == StructuredTaskScope.Subtask.State.SUCCESS)
                    .map(StructuredTaskScope.Subtask::get)
                    .filter(Cutlist::complete)
                    .min(Comparator.comparing(Cutlist::cost));
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private Cutlist runToCompletionRandom(Cutlist cutlist) {
        var random = new Random();
        while (!cutlist.complete() && cutlist.cost() < bestCost.get() && !Thread.interrupted()) {
            var steps = cutlist.nextSteps();
            var index = random.nextInt(steps.size());
            var step = steps.get(index);
            cutlist = step.perform(cutlist);
        }
        bestCost.accumulateAndGet(cutlist.cost(), Math::min);
        return cutlist;
    }

    private Optional<Cutlist> cutClosest(Cutlist cutlist) {
        while (!cutlist.complete()) {
            var closest = cutlist.nextSteps().stream().filter(c -> c instanceof Cut).map(c -> (Cut) c).min(Comparator.comparing(c -> c.remainder()));
            var step = closest.isPresent() ? closest.get() : cutlist.nextSteps().getFirst();
            cutlist = step.perform(cutlist);
        }
        return Optional.of(cutlist);
    }

    private Cutlist startingList() {
        return new Cutlist(
                Lengths.from(Part::part, count(6 * 12, 4), count(9, 8), count(3 * 12, 2), count(5 * 12, 8), count(27, 2), count(16, 8), count(6*12 +3, 2), count(29,4)),
                Lengths.from(Stock::stock, count(93), count(84, 2), count(47, 2), count(44, 3), count(43), count(8*12, 12)),
                List.of(),
                Lengths.from(Part::part));
    }
}
