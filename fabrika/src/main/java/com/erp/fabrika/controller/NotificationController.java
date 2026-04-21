package com.erp.fabrika.controller;

import com.erp.fabrika.dto.NotificationDTO;
import com.erp.fabrika.dto.NotificationAcknowledgeRequest;
import com.erp.fabrika.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/critical-stocks")
    public List<NotificationDTO> getCriticalStocks() {
        return notificationService.getCriticalStockNotificationsForCurrentUser();
    }

    @PostMapping("/critical-stocks/acknowledge")
    public void acknowledge(@RequestBody NotificationAcknowledgeRequest request) {
        notificationService.acknowledgeNotificationForCurrentUser(
                request == null ? null : request.getNotificationId());
    }

    @PostMapping("/critical-stocks/acknowledge-all")
    public void acknowledgeAll() {
        notificationService.acknowledgeAllCurrentForCurrentUser();
    }
}
