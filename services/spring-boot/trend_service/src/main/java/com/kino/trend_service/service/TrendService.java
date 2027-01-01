package com.kino.trend_service.service;

import com.kino.trend_service.dto.Trend;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.errors.InvalidStateStoreException;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class TrendService {
    private final StreamsBuilderFactoryBean streamsBuilderFactoryBean;

    public TrendService(StreamsBuilderFactoryBean streamsBuilderFactoryBean) {
        this.streamsBuilderFactoryBean = streamsBuilderFactoryBean;
    }

    public Map<String, Trend> getTitleTrends(long minutes) {
        return getTrends("title-counts", minutes);
    }

    public Map<String, Trend> getGenreTrends(long minutes) {
        return getTrends("genre-counts", minutes);
    }

    private Map<String, Trend> getTrends(String storeName, long minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("minutes must be greater than zero");
        }

        KafkaStreams kafkaStreams = streamsBuilderFactoryBean.getKafkaStreams();
        if (kafkaStreams == null) {
            throw new TrendStoreUnavailableException(storeName);
        }

        KafkaStreams.State state = kafkaStreams.state();
        if (state != KafkaStreams.State.RUNNING
                && state != KafkaStreams.State.REBALANCING) {
            throw new TrendStoreUnavailableException(storeName);
        }

        StoreQueryParameters<ReadOnlyWindowStore<String, Long>> parameters =
                StoreQueryParameters.fromNameAndType(
                        storeName,
                        QueryableStoreTypes.windowStore()
                );

        try {
            ReadOnlyWindowStore<String, Long> windowStore =
                    kafkaStreams.store(parameters);
            Instant currentTime = Instant.now();
            Instant timeFrom = currentTime.minus(Duration.ofMinutes(minutes));
            Map<String, Trend> trends = new HashMap<>();

            try (KeyValueIterator<Windowed<String>, Long> iterator =
                         windowStore.fetchAll(timeFrom, currentTime)) {
                while (iterator.hasNext()) {
                    var record = iterator.next();
                    trends.put(record.key.key(), Trend.from(record));
                }
            }
            return trends;
        } catch (InvalidStateStoreException exception) {
            throw new TrendStoreUnavailableException(storeName, exception);
        }
    }
}
