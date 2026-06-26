package org.ethelred.cutlist;

import org.apache.commons.lang3.math.Fraction;

public interface Length<T extends Length<T>> extends Comparable<T> {
    Fraction length();
    @Override
    default int compareTo(T o) {
        return length().compareTo(o.length());
    }
}
