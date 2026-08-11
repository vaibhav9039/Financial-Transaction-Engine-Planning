package com.financial.engine.service;

import com.financial.engine.domain.WebhookSubscription;
import com.financial.engine.repository.WebhookSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final WebhookSubscriptionRepository webhookSubscriptionRepository;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    @Transactional(readOnly = true)
    public List<WebhookSubscription> getAllWebhooks() {
        return webhookSubscriptionRepository.findAll();
    }

    @Transactional
    public WebhookSubscription registerWebhook(String url, String eventTypes) {
        WebhookSubscription sub = WebhookSubscription.builder()
                .url(url)
                .eventTypes(eventTypes != null ? eventTypes : "SAGA_COMPLETED,SAGA_REVERTED,COMPLIANCE_HOLD")
                .secret("whsec_" + UUID.randomUUID().toString().replace("-", ""))
                .active(true)
                .build();

        WebhookSubscription saved = webhookSubscriptionRepository.save(sub);
        log.info("Registered Webhook Subscriber [{}] for URL: {}", saved.getId(), saved.getUrl());
        return saved;
    }

    @Transactional
    public void deleteWebhook(UUID id) {
        webhookSubscriptionRepository.deleteById(id);
        log.info("Deleted Webhook Subscriber [{}]", id);
    }

    @Async
    public void dispatchWebhookEvent(String eventType, Object payload) {
        List<WebhookSubscription> activeSubs = webhookSubscriptionRepository.findByActiveTrue();

        for (WebhookSubscription sub : activeSubs) {
            if (sub.getEventTypes().contains(eventType) || sub.getEventTypes().contains("*")) {
                try {
                    String jsonBody = String.format("{\"event\":\"%s\",\"data\":%s}", eventType, payload.toString());
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create(sub.getUrl()))
                            .header("Content-Type", "application/json")
                            .header("X-Financial-Engine-Event", eventType)
                            .header("X-Webhook-Secret", sub.getSecret())
                            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .timeout(Duration.ofSeconds(4))
                            .build();

                    httpClient.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                            .thenAccept(res -> log.info("Dispatched Webhook Event [{}] to {}. Status: {}", eventType, sub.getUrl(), res.statusCode()))
                            .exceptionally(err -> {
                                log.warn("Failed dispatching Webhook Event [{}] to {}: {}", eventType, sub.getUrl(), err.getMessage());
                                return null;
                            });
                } catch (Exception e) {
                    log.warn("Error dispatching webhook event to {}: {}", sub.getUrl(), e.getMessage());
                }
            }
        }
    }
}
