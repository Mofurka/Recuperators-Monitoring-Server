package ru.pss.monitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "ru.pss.monitoring")
public class RecuperatorsMonitoringApplication {

	public static void main(String[] args) {
		SpringApplication.run(RecuperatorsMonitoringApplication.class, args);
	}

}
