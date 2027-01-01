package com.kino.trend_service.service;

public class TrendStoreUnavailableException extends RuntimeException {
    public TrendStoreUnavailableException(String storeName) {
        super("Kafka Streams store '" + storeName + "' is not ready");
    }

    public TrendStoreUnavailableException(String storeName, Throwable cause) {
        super("Kafka Streams store '" + storeName + "' is not ready", cause);
    }
}
