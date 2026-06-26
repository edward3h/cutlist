package org.ethelred.cutlist;

import java.util.function.Supplier;

public class LabelSupplier implements Supplier<String> {
    private int counter;

    // https://stackoverflow.com/questions/41733231/base-26-as-alphabetic-using-javas-integer-tostring
    public static String toAlphabeticRadix(int num) {
        char[] str = Integer.toString(num, 26).toCharArray();
        for (int i = 0; i < str.length; i++) {
            str[i] += (char) (str[i] > '9' ? 10 : 49);
        }
        return new String(str);
    }

    @Override
    public String get() {
        return toAlphabeticRadix(counter++);
    }
}
