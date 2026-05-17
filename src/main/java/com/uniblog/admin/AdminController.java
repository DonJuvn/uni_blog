package com.uniblog.admin;

import com.uniblog.admin.dto.AdminUserResponse;
import com.uniblog.admin.dto.StatsResponse;
import com.uniblog.user.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    @Operation(summary = "Get all users (paginated)")
    public ResponseEntity<Page<AdminUserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.getAllUsers(page, size));
    }

    @PutMapping("/users/{id}/role")
    @Operation(summary = "Change user role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> changeUserRole(
            @PathVariable UUID id,
            @RequestParam Role role) {
        adminService.changeUserRole(id, role);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/users/{id}/ban")
    @Operation(summary = "Toggle user ban status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> toggleBan(@PathVariable UUID id) {
        adminService.toggleBan(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats")
    @Operation(summary = "Get platform statistics")
    public ResponseEntity<StatsResponse> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    @DeleteMapping("/posts/{id}")
    @Operation(summary = "Delete any post")
    public ResponseEntity<Void> deletePost(@PathVariable UUID id) {
        adminService.deletePost(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/comments/{id}")
    @Operation(summary = "Delete any comment")
    public ResponseEntity<Void> deleteComment(@PathVariable UUID id) {
        adminService.deleteComment(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/export/users")
    @Operation(summary = "Export users to CSV")
    public ResponseEntity<byte[]> exportUsersToCsv() {
        byte[] csvData = adminService.exportUsersToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=users.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csvData);
    }

    @GetMapping("/export/posts")
    @Operation(summary = "Export posts to CSV")
    public ResponseEntity<byte[]> exportPostsToCsv() {
        byte[] csvData = adminService.exportPostsToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=posts.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csvData);
    }
}
