package com.uniblog.user;

import com.uniblog.user.dto.SubscriptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/{id}/subscribe")
    @Operation(summary = "Subscribe to or unsubscribe from a user")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Boolean> toggleSubscription(
            @PathVariable UUID id,
            Authentication authentication) {
        String username = authentication.getName();
        boolean isSubscribed = subscriptionService.toggleSubscription(id, username);
        return ResponseEntity.ok(isSubscribed);
    }

    @GetMapping("/{id}/subscribers")
    @Operation(summary = "Get list of subscribers")
    public ResponseEntity<List<SubscriptionResponse>> getSubscribers(@PathVariable UUID id) {
        return ResponseEntity.ok(subscriptionService.getSubscribers(id));
    }

    @GetMapping("/{id}/following")
    @Operation(summary = "Get list of users being followed")
    public ResponseEntity<List<SubscriptionResponse>> getFollowing(@PathVariable UUID id) {
        return ResponseEntity.ok(subscriptionService.getFollowing(id));
    }

    @GetMapping("/me/feed")
    @Operation(summary = "Get feed from subscribed authors")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<UUID>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(subscriptionService.getFeedByUsername(username, page, size));
    }
}
