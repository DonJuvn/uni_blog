package com.uniblog.audit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponse {

    private Long id;
    private UUID actorId;
    private String actorUsername;
    private String action;
    private String entityType;
    private UUID entityId;
    private String ipAddress;
    private LocalDateTime createdAt;
}
