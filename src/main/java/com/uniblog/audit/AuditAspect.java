package com.uniblog.audit;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @AfterReturning("@annotation(auditable)")
    public void auditMethodExecution(Auditable auditable) {
        try {
            UUID actorId = extractActorId();
            String ipAddress = extractIpAddress();
            String action = auditable.value();
            String entityType = auditable.entityType();

            auditLogService.log(actorId, action, entityType, null, ipAddress);
        } catch (Exception e) {
            // Don't throw exceptions from audit aspect to avoid breaking business logic
        }
    }

    private UUID extractActorId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof UUID) {
                    return (UUID) principal;
                }
                // Handle string username case
                if (principal instanceof String) {
                    return null; // Can't extract ID from username directly
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }

    private String extractIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            // Ignore
        }
        return null;
    }
}
