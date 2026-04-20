package com.example.webhooksolver;

import com.example.webhooksolver.config.SolverProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(SolverProperties.class)
public class WebhookSolverApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebhookSolverApplication.class, args);
	}

}
