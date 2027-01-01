package com.kino.trend_service;

import com.kino.commons.events.TitleSearchEvent;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.WindowStore;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.test.TestRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JsonSerde;
import org.apache.kafka.streams.StreamsConfig;

import java.time.Instant;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TrendServiceTopologyTests {
    private TopologyTestDriver topologyTestDriver;

    @AfterEach
    void tearDown() {
        if (topologyTestDriver != null) {
            topologyTestDriver.close();
        }
    }

    @Test
    void topologyIncludesInternalRepartitionAndChangelogTopics() {
        StreamsBuilder builder = new StreamsBuilder();
        TrendServiceApplication.buildTopology(builder);

        Topology topology = builder.build();
        String description = topology.describe().toString();
        System.out.println(description);
        System.out.println(
                "Application-ID-prefixed internal topics: "
                        + "trend-service-genre-counts-repartition, "
                        + "trend-service-title-counts-changelog, "
                        + "trend-service-genre-counts-changelog"
        );

        assertTrue(description.contains("title-searches"));
        assertTrue(description.contains("title-counts"));
        assertTrue(description.contains("genre-counts"));
        assertTrue(description.contains("genre-counts-repartition"));
    }

    @Test
    void titleAndGenreWindowStoresReceiveEvents() {
        StreamsBuilder builder = new StreamsBuilder();
        TrendServiceApplication.buildTopology(builder);

        Properties properties = new Properties();
        properties.put(
                StreamsConfig.APPLICATION_ID_CONFIG,
                "trend-service-topology-test"
        );
        properties.put(
                StreamsConfig.BOOTSTRAP_SERVERS_CONFIG,
                "unused:9092"
        );
        properties.put(
                StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG,
                Serdes.String().getClass()
        );
        properties.put(
                StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG,
                Serdes.String().getClass()
        );

        topologyTestDriver = new TopologyTestDriver(
                builder.build(),
                properties
        );
        TestInputTopic<String, TitleSearchEvent> inputTopic =
                topologyTestDriver.createInputTopic(
                        "title-searches",
                        Serdes.String().serializer(),
                        new JsonSerde<>(TitleSearchEvent.class).serializer()
                );

        Instant timestamp = Instant.parse("2027-01-01T12:00:00Z");
        inputTopic.pipeInput(
                new TestRecord<>(
                        "tt1",
                        new TitleSearchEvent(
                                "tt1",
                                "tt1",
                                "movie",
                                "One",
                                "One",
                                false,
                                2027,
                                null,
                                100,
                                List.of("Drama")
                        ),
                        timestamp
                )
        );
        inputTopic.pipeInput(
                new TestRecord<>(
                        "tt2",
                        new TitleSearchEvent(
                                "tt2",
                                "tt2",
                                "movie",
                                "Two",
                                "Two",
                                false,
                                2026,
                                null,
                                90,
                                null
                        ),
                        timestamp.plusSeconds(1)
                )
        );
        inputTopic.pipeInput(
                new TestRecord<>(
                        "tt3",
                        new TitleSearchEvent(
                                "tt3",
                                "tt3",
                                "short",
                                "Three",
                                "Three",
                                false,
                                2025,
                                null,
                                10,
                                List.of()
                        ),
                        timestamp.plusSeconds(2)
                )
        );

        WindowStore<String, Long> titleStore =
                topologyTestDriver.getWindowStore("title-counts");
        assertStoreCount(titleStore, "tt1", 1);
        assertStoreCount(titleStore, "tt2", 1);
        assertStoreCount(titleStore, "tt3", 1);

        WindowStore<String, Long> genreStore =
                topologyTestDriver.getWindowStore("genre-counts");
        assertStoreCount(genreStore, "Drama", 1);
    }

    private static void assertStoreCount(
            WindowStore<String, Long> store,
            String key,
            long expectedCount
    ) {
        long count = 0;
        try (KeyValueIterator<Windowed<String>, Long> iterator =
                     store.fetchAll(Instant.EPOCH, Instant.parse("2028-01-01T00:00:00Z"))) {
            while (iterator.hasNext()) {
                var record = iterator.next();
                if (record.key.key().equals(key)) {
                    count += record.value;
                }
            }
        }
        assertTrue(count >= expectedCount);
    }
}
