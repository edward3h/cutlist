package org.ethelred.cutlist;

import java.util.ArrayList;
import java.util.List;

public sealed interface Step permits BuyStock, Cut {
    Cutlist perform(Cutlist previous);

    int cost();

    default <T> List<T> listWith(List<T> self, T toAdd) {
        var mutable = new ArrayList<>(self);
        mutable.add(toAdd);
        return List.copyOf(mutable);
    }
}
