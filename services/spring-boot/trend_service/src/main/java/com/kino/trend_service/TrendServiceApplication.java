package com.kino.trend_service;

import com.kino.commons.events.TitleSearchEvent;
import com.kino.trend_service.common.Utils;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.errors.StreamsUncaughtExceptionHandler;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.kafka.StreamsBuilderFactoryBeanCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.util.Collections;
import java.time.Duration;

@EnableKafkaStreams
@SpringBootApplication
public class TrendServiceApplication {
	private static final Logger logger = LoggerFactory.getLogger(TrendServiceApplication.class);

	@Bean
	public KStream<String, TitleSearchEvent> kStream(StreamsBuilder builder) {
		return buildTopology(builder);
	}

	public static KStream<String, TitleSearchEvent> buildTopology(StreamsBuilder builder) {
		KStream<String, TitleSearchEvent> stream = builder.stream(
				"title-searches",
				Consumed.with(Serdes.String(), new JsonSerde<>(TitleSearchEvent.class))
		);

		long minutes = Long.parseLong(Utils.MIN_WINDOW_TIME_MINUTES);

		// Group by title and window for 3 minutes
		stream.groupByKey()
				.windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(minutes)))
				.count(Materialized.as("title-counts"));

		// Group by genre and window for 3 minutes
		stream.flatMapValues(TrendServiceApplication::getGenresOrEmpty)
				.groupBy((key, value) -> value, Grouped.with(Serdes.String(), Serdes.String()))
				.windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(minutes)))
				.count(Materialized.as("genre-counts"));
		return stream;
	}

	@Bean
	public StreamsBuilderFactoryBeanCustomizer streamsBuilderFactoryBeanCustomizer() {
		return factoryBean -> factoryBean.setStreamsUncaughtExceptionHandler(
				(StreamsUncaughtExceptionHandler) throwable -> {
					logger.error("Kafka Streams uncaught exception", throwable);
					return StreamsUncaughtExceptionHandler.StreamThreadExceptionResponse.REPLACE_THREAD;
				}
		);
	}

	public static void main(String[] args) {
		SpringApplication.run(TrendServiceApplication.class, args);
	}

	private static Iterable<String> getGenresOrEmpty(TitleSearchEvent event) {
		return event.genres != null ? event.genres : Collections.emptyList();
	}
}
