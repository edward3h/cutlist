package org.ethelred.cutlist;

import org.apache.commons.lang3.math.Fraction;

public record BuyStock(int length) implements Step {
    @Override
    public Cutlist perform(Cutlist previous) {
        return new Cutlist(
                previous.requiredParts(),
                previous.stock().add(Stock.stock(length)),
                listWith(previous.steps(), this),
                previous.cutParts()
        );
    }

    @Override
    public int cost() {
        return 1;
    }
}
