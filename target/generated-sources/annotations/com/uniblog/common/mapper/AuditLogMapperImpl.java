package com.uniblog.common.mapper;

import com.uniblog.audit.AuditLog;
import com.uniblog.audit.dto.AuditLogResponse;
import com.uniblog.user.User;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-18T02:21:16+0500",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.2 (Homebrew)"
)
@Component
public class AuditLogMapperImpl implements AuditLogMapper {

    @Override
    public AuditLogResponse toAuditLogResponse(AuditLog auditLog) {
        if ( auditLog == null ) {
            return null;
        }

        AuditLogResponse.AuditLogResponseBuilder auditLogResponse = AuditLogResponse.builder();

        auditLogResponse.actorId( auditLogActorId( auditLog ) );
        auditLogResponse.actorUsername( auditLogActorUsername( auditLog ) );
        auditLogResponse.entityType( auditLog.getEntityType() );
        auditLogResponse.entityId( auditLog.getEntityId() );
        auditLogResponse.ipAddress( auditLog.getIpAddress() );
        auditLogResponse.createdAt( auditLog.getCreatedAt() );
        auditLogResponse.id( auditLog.getId() );
        auditLogResponse.action( auditLog.getAction() );

        return auditLogResponse.build();
    }

    private UUID auditLogActorId(AuditLog auditLog) {
        User actor = auditLog.getActor();
        if ( actor == null ) {
            return null;
        }
        return actor.getId();
    }

    private String auditLogActorUsername(AuditLog auditLog) {
        User actor = auditLog.getActor();
        if ( actor == null ) {
            return null;
        }
        return actor.getUsername();
    }
}
