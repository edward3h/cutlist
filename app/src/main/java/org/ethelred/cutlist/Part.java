package org.ethelred.cutlist;

import org.apache.commons.lang3.math.Fraction;

public record Part(Fraction length)  implements Length<Part> {
    @Override
    public int compareTo(Part o) {
        return length.compareTo(o.length);
    }

    @Override
    public String toString() {
        return length.toProperString();
    }

    static Part part(int value) {
        return new Part(Fraction.getReducedFraction(value, 1));
    }
}
