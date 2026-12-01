package com.saas.integration.service;

import org.springframework.stereotype.Service;

@Service
public class PermissionService {

    public void checkEscalatePermission(String role) {
        if (role == null || !("AGENT".equalsIgnoreCase(role) || "OPERATOR".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role))) {
            throw new SecurityException("Agent does not have permission to escalate cases. Required role: AGENT, OPERATOR or ADMIN");
        }
    }

    public void checkOperatorPermission(String role) {
        if (role == null || !("OPERATOR".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role))) {
            throw new SecurityException("Operator permission required");
        }
    }
}
