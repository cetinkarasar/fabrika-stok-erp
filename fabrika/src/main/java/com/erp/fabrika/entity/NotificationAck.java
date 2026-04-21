package com.erp.fabrika.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "notification_ack",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "notification_id"})
)
@Getter
@Setter
@NoArgsConstructor
public class NotificationAck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "notification_id", nullable = false, length = 256)
    private String notificationId;

    @Column(name = "acknowledged_at", nullable = false)
    private Instant acknowledgedAt;
}
