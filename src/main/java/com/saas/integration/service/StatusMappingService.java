package com.saas.integration.service;

import com.saas.integration.model.StatusMapping;
import com.saas.integration.repository.StatusMappingRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatusMappingService {

    private final StatusMappingRepository statusMappingRepository;

    @PostConstruct
    public void seedMappings() {
        if (statusMappingRepository.count() == 0) {
            createMapping("OPEN", "ESCALATED", "Issue created in engineering");
            createMapping("IN_PROGRESS", "IN_PROGRESS", "Engineering actively working");
            createMapping("RESOLVED", "RESOLVED", "Engineering marked fixed");
            createMapping("CLOSED", "CLOSED", "Issue closed");
            createMapping("BLOCKED", "WAITING_ON_CUSTOMER", "Blocked, needs customer input");
            log.info("Seeded default status mappings");
        }
    }

    private void createMapping(String eng, String support, String desc) {
        StatusMapping m = new StatusMapping();
        m.setEngineeringStatus(eng);
        m.setSupportStatus(support);
        m.setDescription(desc);
        statusMappingRepository.save(m);
    }

    public Optional<String> mapToSupportStatus(String engineeringStatus) {
        return statusMappingRepository.findByEngineeringStatusAndActiveTrue(engineeringStatus)
                .map(StatusMapping::getSupportStatus);
    }
}
