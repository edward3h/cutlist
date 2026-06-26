package org.ethelred.cutlist;

import org.apache.commons.lang3.math.Fraction;

import java.util.Comparator;

public record Cut(Part part, Stock stock) implements Step{
    public static final Comparator<Cut> COMPARATOR = Comparator.comparing(Cut::part).thenComparing(Cut::stock);
    public static final Part KERF = new Part(Fraction.getReducedFraction(1, 4));

    @Override
    public Cutlist perform(Cutlist previous) {
        var newStock = stock.cut(part).cut(KERF);
//        if (newStock.compareTo(previous.requiredParts().shortest()) < 0) {
//            newStock = Fraction.ZERO;
//        }

        return new Cutlist(
                previous.requiredParts().remove(part),
                previous.stock().replace(stock, newStock),
                listWith(previous.steps(), this),
                previous.cutParts().add(part)
        );
    }

    @Override
    public int cost() {
        return 0;
    }

    Fraction remainder() {
        return stock.length().subtract(part.length()).subtract(KERF.length());
    }
}
