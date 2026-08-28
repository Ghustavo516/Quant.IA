package com.tracker.deepvalue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {RabbitAutoConfiguration.class})
public class DeepvalueApplication {

	public static void main(String[] args) {
		SpringApplication.run(DeepvalueApplication.class, args);
	}

}
