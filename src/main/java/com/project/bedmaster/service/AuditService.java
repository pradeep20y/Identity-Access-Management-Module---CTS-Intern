package com.project.bedmaster.service;

import com.project.bedmaster.entity.AuditLog;
import com.project.bedmaster.repository.AuditRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditService {

    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Async // Runs in background thread
    @Transactional(propagation = Propagation.REQUIRES_NEW) // Independent transaction
    public void saveAuditLog(Long userId, String action, String resource, String inputMetadata, String outputMetadata) {
        AuditLog log = new AuditLog();
        log.setUserID(userId);
        log.setAction(action);
        log.setResource(resource);
        log.setTimestamp(LocalDateTime.now());
        log.setInputMetadata(inputMetadata);
        log.setOutputMetadata(outputMetadata);

        auditRepository.save(log);
    }
}
