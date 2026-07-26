package ch.cern.dto;

import java.time.Instant;

public record RawDataHeader(DeviceSource source, Instant triggeredTimestamp, Instant receptionTimestamp) { }
