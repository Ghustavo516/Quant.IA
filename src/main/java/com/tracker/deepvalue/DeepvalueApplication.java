package com.tracker.deepvalue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication(exclude = {RabbitAutoConfiguration.class})
@EnableJpaAuditing
public class DeepvalueApplication {

	public static void main(String[] args) {
		SpringApplication.run(DeepvalueApplication.class, args);
	}

}
