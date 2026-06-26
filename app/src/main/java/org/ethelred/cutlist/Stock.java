package org.ethelred.cutlist;

import org.apache.commons.lang3.math.Fraction;

import java.util.function.Supplier;

public record Stock(String label, Fraction length) implements Length<Stock> {
    private static Supplier<String> labelSupplier = new LabelSupplier();

    @Override
    public int compareTo(Stock o) {
        return length.compareTo(o.length);
    }

    @Override
    public String toString() {
        return label.toUpperCase();
    }

    public static Stock stock(String label, int value) {
        return new Stock(label, Fraction.getReducedFraction(value, 1));
    }

    public static Stock stock(int value) {
        return stock(labelSupplier.get() + "_" + value, value);
    }

    Stock cut(Part part) {
        return new Stock(label, length.subtract(part.length()));
    }
}
