package ch.cern.dto;

import ch.cern.Batchable;

import java.time.Instant;

public record RawData(RawDataHeader header, byte[] values) implements Batchable<Instant> {
    @Override
    public Instant timestamp() {
        return header.triggeredTimestamp();
    }

    @Override
    public boolean isWithinRange(Instant from, Instant to) {
        var t = header.triggeredTimestamp();
        return !t.isBefore(from) && t.isBefore(to);
    }
}
