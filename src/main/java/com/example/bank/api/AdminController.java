package com.example.bank.api;

import lombok.RequiredArgsConstructor;
import org.axonframework.config.EventProcessingConfiguration;
import org.axonframework.eventhandling.TrackingEventProcessor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final EventProcessingConfiguration eventProcessingConfiguration;

    @PostMapping("/replay")
    public ResponseEntity<String> replayProjection(@RequestParam String projectionName) {
        eventProcessingConfiguration.eventProcessor(projectionName, TrackingEventProcessor.class)
                .ifPresent(processor -> {
                    processor.shutDown();
                    processor.resetTokens();
                    processor.start();
                });
        return ResponseEntity.ok("Replay started for projection: " + projectionName);
    }
}
