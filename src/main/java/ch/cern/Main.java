package ch.cern;

import ch.cern.dto.DeviceSource;
import ch.cern.dto.RawData;
import ch.cern.dto.RawDataHeader;

import java.time.Instant;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Stream;


public class Main {
    public static void main(String[] args) {
        var source = new DeviceSource("QPS");
        var random = new Random();
        Supplier<RawData> dataProducer = () -> {
            Instant now = Instant.now();
            byte[] data = new byte[1024];
            random.nextBytes(data);
            return new RawData(new RawDataHeader(source, now.minusSeconds(1), now), data);
        };

        final int n = 1000;
        final Instant now = Instant.now();
        final Instant from = now.minusSeconds(1);
        Stream<RawData> rawDataStream = Stream.generate(dataProducer).limit(n);
        new CborSequenceBuilder<>(rawDataStream)
                .bucket(from, t -> t.plusNanos(10000))
                .forEach(CborSequenceBuilder::toSequenceOnDisk);
    }
}