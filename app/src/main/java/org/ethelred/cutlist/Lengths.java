package org.ethelred.cutlist;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Lengths<T extends Length<T>> implements Iterable<T> {
    private final List<T> lengths;

    public static <T extends Length<T>> Lengths<T> from(IntFunction<T> constructorOfT, Count... counts) {
        return new Lengths<>(
                Stream.of(counts)
                        .flatMap(c -> IntStream.range(0, c.count).mapToObj(_ -> constructorOfT.apply(c.size)))
                        .toList()
        );
    }

    private Lengths(List<T> value) {
        lengths = List.copyOf(value);
    }

    boolean isEmpty() {
        return lengths.isEmpty();
    }

    private Lengths<T> mutate(Consumer<List<T>> listConsumer) {
        var mutable = new ArrayList<>(lengths);
        listConsumer.accept(mutable);
        return new Lengths<>(mutable);
    }

    Lengths<T> remove(T length) {
        return mutate(list -> list.remove(length));
    }

    Lengths<T> replace(T oldLength, T newLength) {
        return mutate(list -> {
            list.remove(oldLength);
            list.add(newLength);
        });
    }

    Lengths<T> add(T length) {
        return mutate(list -> list.add(length));
    }

    @SuppressWarnings("rawtypes")
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Lengths oLengths = (Lengths) o;
        return Objects.equals(lengths, oLengths.lengths);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lengths);
    }

    int size() {
        return lengths.size();
    }

    @Override
    public Iterator<T> iterator() {
        return lengths.iterator();
    }

    public record Count(int size, int count) implements Comparable<Count> {
        @Override
        public int compareTo(Count o) {
            return Integer.compare(size, o.size);
        }
    }

    static Count count(int size, int count) {
        return new Count(size, count);
    }

    static Count count(int size) {
        return count(size, 1);
    }

}
