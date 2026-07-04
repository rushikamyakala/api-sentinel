package com.apisentinel.controller;

import com.apisentinel.dto.response.ApiResult;
import com.apisentinel.dto.response.NotificationResponse;
import com.apisentinel.notification.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "User notification management")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Get all notifications")
    public ResponseEntity<ApiResult<Page<NotificationResponse>>> getAll(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResult.success(notificationService.getNotifications(pageable)));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count")
    public ResponseEntity<ApiResult<Long>> unreadCount() {
        return ResponseEntity.ok(ApiResult.success(notificationService.getUnreadCount()));
    }

    @PostMapping("/mark-all-read")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<ApiResult<Void>> markAllRead() {
        notificationService.markAllRead();
        return ResponseEntity.ok(ApiResult.success("All notifications marked as read", null));
    }
}
