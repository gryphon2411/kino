package com.kino.trend_service.dto;

import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Windowed;

public record Trend(Long count, String startTime, String endTime) {
    public static Trend from(KeyValue<Windowed<String>, Long> record) {
        return new Trend(
                record.value,
                record.key.window().startTime().toString(),
                record.key.window().endTime().toString()
        );
    }
}
