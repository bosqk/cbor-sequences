package ch.cern;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.cbor.CBORFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record CborSequenceBuilder<K extends Comparable<K>, T extends Batchable<K>>(Stream<T> stream) {
    private static final ObjectMapper cborMapper = new ObjectMapper(new CBORFactory()).registerModule(new JavaTimeModule());

    public CborSequenceBuilder<K, T> withinRange(K from, K to) {
        return new CborSequenceBuilder<>(stream.filter(d -> d.isWithinRange(from, to)));
    }

    public Stream<T> withinRangeStream(K from, K to) {
        return withinRange(from, to).stream();
    }

    public Map<K, List<T>> bucket(K sequenceStart, Function<K, K> nextWindow) {
        // let's assume each group fits into memory, so we collect here
        return stream.collect(
                Collectors.groupingBy(
                        d -> bucketFor(d.timestamp(), sequenceStart, nextWindow),
                        TreeMap::new,
                        Collectors.toList()
                ));
    }

    private K bucketFor(K timestamp, K origin, Function<K, K> nextBucket) {
        K start = origin;
        while (true) {
            K next = nextBucket.apply(start);
            if (timestamp.compareTo(next) < 0) return start;
            start = next;
        }
    }

    public static <K, T> void toSequenceOnDisk(K key, List<T> dataList) {
        var filename = String.format("cbor/%s.cborseq", key.toString());
        var file = new File(filename);
        // this does nothing if the file exists
        boolean createdDir = file.getParentFile().mkdirs();
        try (var out = new FileOutputStream(file); var gen = cborMapper.getFactory().createGenerator(out)) {
            for (T dataEnvelope : dataList) {
                cborMapper.writeValue(gen, dataEnvelope);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
