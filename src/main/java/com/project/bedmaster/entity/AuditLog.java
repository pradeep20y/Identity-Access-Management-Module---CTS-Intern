package com.project.bedmaster.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long auditID;

    private Long userID;
    private String action;
    private String resource;
    private LocalDateTime timestamp;

    @Column(name = "input_metadata", columnDefinition = "TEXT")
    private String inputMetadata;

    @Column(name = "output_metadata", columnDefinition = "TEXT")
    private String outputMetadata;
}