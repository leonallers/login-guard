package de.leonallers.loginguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LoginguardApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoginguardApplication.class, args);
	}

}
