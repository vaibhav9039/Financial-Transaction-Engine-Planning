package com.financial.engine.controller;

import com.financial.engine.saga.SagaEventEmitterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/saga")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SagaStreamController {

    private final SagaEventEmitterService eventEmitterService;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamSagaEvents() {
        return eventEmitterService.registerEmitter();
    }
}
