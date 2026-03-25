package com.project.bedmaster.repository;

import com.project.bedmaster.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    // Standard CRUD operations are inherited

}