package com.erp.fabrika.dto;

import java.time.Instant;
import lombok.Data;

@Data
public class NotificationDTO {
    private String id;
    private String title;
    private String message;
    private String type;
    private Instant createdAt;
}
