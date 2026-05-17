package com.uniblog.common.mapper;

import com.uniblog.audit.AuditLog;
import com.uniblog.audit.dto.AuditLogResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    @Mapping(source = "actor.id", target = "actorId")
    @Mapping(source = "actor.username", target = "actorUsername")
    @Mapping(source = "entityType", target = "entityType")
    @Mapping(source = "entityId", target = "entityId")
    @Mapping(source = "ipAddress", target = "ipAddress")
    @Mapping(source = "createdAt", target = "createdAt")
    AuditLogResponse toAuditLogResponse(AuditLog auditLog);
}
