package com.uniblog.notification;

import com.uniblog.common.exception.ForbiddenException;
import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.notification.dto.NotificationResponse;
import com.uniblog.user.User;
import com.uniblog.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final JavaMailSender javaMailSender;

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(String username, int page, int size) {
        User user = getUserByUsername(username);
        Pageable pageable = PageRequest.of(page, size);
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(user.getId(), pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public void markAsRead(UUID notificationId, String username) {
        User user = getUserByUsername(username);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        if (!notification.getRecipient().getId().equals(user.getId())) {
            throw new ForbiddenException("You can only mark your own notifications as read");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(String username) {
        User user = getUserByUsername(username);
        notificationRepository.markAllAsRead(user.getId());
    }

    @Transactional
    public void createNotification(UUID recipientId, NotificationType type, String payload) {
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", recipientId));

        Notification notification = Notification.builder()
                .recipient(recipient)
                .type(type)
                .payload(payload)
                .build();

        notificationRepository.save(notification);
        sendEmailNotification(notification);
    }

    private void sendEmailNotification(Notification notification) {
        try {
            if (javaMailSender != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(notification.getRecipient().getEmail());
                message.setSubject("New Notification: " + notification.getType());
                message.setText(notification.getPayload());
                javaMailSender.send(message);
            } else {
                log.info("Email notification (not sent - no mailer configured): Type={}, Payload={}",
                        notification.getType(), notification.getPayload());
            }
        } catch (Exception e) {
            log.error("Failed to send email notification", e);
        }
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType())
                .payload(notification.getPayload())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }
}
