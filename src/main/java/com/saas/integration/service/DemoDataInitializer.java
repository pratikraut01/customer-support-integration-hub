package com.saas.integration.service;

import com.saas.integration.provider.MockSupportProvider;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DemoDataInitializer {

    private final MockSupportProvider supportProvider;

    @PostConstruct
    public void init() {
        supportProvider.seedCase("CASE-100", "OPEN");
        supportProvider.seedCase("CASE-101", "OPEN");
        supportProvider.seedCase("CASE-123", "OPEN");
    }
}
