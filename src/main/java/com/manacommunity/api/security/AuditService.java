package com.manacommunity.api.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service("legacyOpsAuditService")
public class AuditService {
    public void record(AuditAction action, AuditModule module, String entityName, String entityId,
                       String oldValue, String newValue) {
        log.info("AUDIT [{} / {}] {}#{} -> {}", module, action, entityName, entityId, newValue);
    }
    public void recordRequired(AuditAction action, AuditModule module, String entityName, String entityId,
                               String oldValue, String newValue) {
        record(action, module, entityName, entityId, oldValue, newValue);
    }
}
