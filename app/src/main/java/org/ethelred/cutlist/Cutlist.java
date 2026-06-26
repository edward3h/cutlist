package org.ethelred.cutlist;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record Cutlist(
        Lengths<Part> requiredParts,
        Lengths<Stock> stock,
        List<Step> steps,
        Lengths<Part> cutParts
) {
    int cost() {
        return steps.stream().mapToInt(Step::cost).sum();
    }

    boolean complete() {
        return requiredParts.isEmpty();
    }

    List<Step> nextSteps() {
        if (complete()) {
            return List.of();
        }
        List<Step> result = new ArrayList<>(requiredParts.size() * stock.size() + 1);
        for (var part: requiredParts) {
            for (var piece: stock) {
                if (piece.length().compareTo(part.length()) > 0) {
                    result.add(new Cut(part, piece));
                }
            }
        }

        if (result.isEmpty()) {
            return List.of(new BuyStock(8*12));
        }
        return List.copyOf(result);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cutlist cutlist = (Cutlist) o;
        return Objects.equals(equivalentSteps(steps), equivalentSteps(cutlist.steps));
    }

    @Override
    public int hashCode() {
        return Objects.hash(equivalentSteps(steps));
    }

    List<Step> equivalentSteps(List<Step> steps) {
        var mutable = new ArrayList<>(steps);
        mutable.sort(this::stepEquivalence);
        return mutable;
    }

    private int stepEquivalence(Step a, Step b) {
        if (a.equals(b)) {
            return 0;
        }
        return switch (a) {
            case BuyStock ab -> switch (b) {
                case BuyStock bb -> Integer.compare(ab.length(), bb.length());
                case Cut ignore -> -1;
            };
            case Cut ac -> switch (b) {
                case BuyStock ignore -> 1;
                case Cut bc -> Cut.COMPARATOR.compare(ac, bc);
            };
        };
    }
}
