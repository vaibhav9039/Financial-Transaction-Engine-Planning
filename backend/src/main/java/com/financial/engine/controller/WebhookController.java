package com.financial.engine.controller;

import com.financial.engine.domain.WebhookSubscription;
import com.financial.engine.service.WebhookService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WebhookController {

    private final WebhookService webhookService;

    @GetMapping
    public ResponseEntity<List<WebhookSubscription>> getWebhooks() {
        return ResponseEntity.ok(webhookService.getAllWebhooks());
    }

    @PostMapping
    public ResponseEntity<WebhookSubscription> registerWebhook(@RequestBody RegisterWebhookRequest req) {
        WebhookSubscription created = webhookService.registerWebhook(req.getUrl(), req.getEventTypes());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWebhook(@PathVariable UUID id) {
        webhookService.deleteWebhook(id);
        return ResponseEntity.noContent().build();
    }

    @Data
    public static class RegisterWebhookRequest {
        private String url;
        private String eventTypes;
    }
}
