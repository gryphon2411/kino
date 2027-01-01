package com.kino.trend_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = TrendServiceApplication.class, properties = {
		"SERVICE_PORT=8080",
		"SERVICE_LOGGING_LEVEL=INFO",
		"KAFKA_HOSTS=localhost:9092",
		"KAFKA_USERNAME=root",
		"KAFKA_PASSWORD=test-password",
		"spring.kafka.streams.auto-startup=false",
		"spring.security.oauth2.resourceserver.jwt.issuer-uri=http://auth-service:8081/api/v1/auth",
		"spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://auth-service:8081/api/v1/auth/oauth2/jwks",
		"spring.security.oauth2.resourceserver.jwt.audiences=kino-data-internal"
})
class TrendServiceApplicationTests {
	@Autowired
	private StreamsBuilderFactoryBean streamsBuilderFactoryBean;

	@Test
	void contextLoads() {
		assertNotNull(streamsBuilderFactoryBean);
		assertNotNull(
				streamsBuilderFactoryBean.getStreamsUncaughtExceptionHandler()
		);
	}

}
