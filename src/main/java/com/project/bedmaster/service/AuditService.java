package com.project.bedmaster.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.bedmaster.entity.AuditLog;
import com.project.bedmaster.repository.AuditRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AuditService {

    @Autowired
    private AuditRepository auditRepository;

    @Async // Runs in background thread
//    @Transactional(propagation = Propagation.REQUIRES_NEW) // Independent transaction
    public void saveAuditLog(Long userId, String action, String resource, Map<String, Object> meta) {
        AuditLog log = new AuditLog();
        log.setUserID(userId);
        log.setAction(action);
        log.setResource(resource);
        log.setTimestamp(LocalDateTime.now());

        // Convert Map to JSON String (using Jackson)
        try {
            log.setMetadata(new ObjectMapper().writeValueAsString(meta));
        } catch (JsonProcessingException e) {
            log.setMetadata("Error encoding metadata");
        }

        auditRepository.save(log);
    }
}
