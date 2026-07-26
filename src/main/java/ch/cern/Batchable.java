package ch.cern;

public interface Batchable<K extends Comparable<K>> {
    K timestamp();
    boolean isWithinRange(K from, K to);
}
