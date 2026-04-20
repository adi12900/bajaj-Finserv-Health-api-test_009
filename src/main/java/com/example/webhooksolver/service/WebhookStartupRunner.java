package com.example.webhooksolver.service;

import com.example.webhooksolver.config.SolverProperties;
import com.example.webhooksolver.model.GenerateWebhookRequest;
import com.example.webhooksolver.model.GenerateWebhookResponse;
import com.example.webhooksolver.model.SubmitSolutionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@ConditionalOnProperty(name = "solver.enabled", havingValue = "true", matchIfMissing = true)
public class WebhookStartupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(WebhookStartupRunner.class);

    private final WebClient webClient;
    private final SolverProperties solverProperties;
    private final SqlSolutionService sqlSolutionService;

    public WebhookStartupRunner(
            WebClient.Builder webClientBuilder,
            SolverProperties solverProperties,
            SqlSolutionService sqlSolutionService
    ) {
        this.webClient = webClientBuilder.build();
        this.solverProperties = solverProperties;
        this.sqlSolutionService = sqlSolutionService;
    }

    @Override
    public void run(ApplicationArguments args) {
        GenerateWebhookResponse webhookResponse = requestWebhookDetails();

        String finalQuery = sqlSolutionService.solveAndStore();
        String submitUrl = resolveSubmitUrl(webhookResponse.webhook());

        webClient.post()
                .uri(submitUrl)
            .header(HttpHeaders.AUTHORIZATION, webhookResponse.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new SubmitSolutionRequest(finalQuery))
                .retrieve()
                .toBodilessEntity()
                .block();

        log.info("Successfully submitted SQL solution to {}", submitUrl);
    }

    private GenerateWebhookResponse requestWebhookDetails() {
        GenerateWebhookRequest request = new GenerateWebhookRequest(
                solverProperties.getName(),
                solverProperties.getRegNo(),
                solverProperties.getEmail()
        );

        GenerateWebhookResponse response = webClient.post()
                .uri(solverProperties.getGenerateWebhookUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block();

        if (response == null || response.webhook() == null || response.accessToken() == null) {
            throw new IllegalStateException("generateWebhook response is missing webhook or accessToken.");
        }

        return response;
    }

    private String resolveSubmitUrl(String webhookUrl) {
        if (webhookUrl != null && !webhookUrl.isBlank()) {
            return webhookUrl;
        }

        return solverProperties.getFallbackSubmitUrl();
    }
}
