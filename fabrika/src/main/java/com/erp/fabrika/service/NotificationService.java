package com.erp.fabrika.service;

import com.erp.fabrika.dto.NotificationDTO;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.DepoUrunStok;
import com.erp.fabrika.entity.NotificationAck;
import com.erp.fabrika.entity.RoleName;
import com.erp.fabrika.entity.User;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.DepoUrunStokRepository;
import com.erp.fabrika.repository.NotificationAckRepository;
import com.erp.fabrika.repository.UserRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserRepository userRepository;
    private final DepoRepository depoRepository;
    private final DepoUrunStokRepository depoUrunStokRepository;
    private final NotificationAckRepository notificationAckRepository;

    @Transactional(readOnly = true)
    public List<NotificationDTO> getCriticalStockNotificationsForCurrentUser() {
        User user = resolveCurrentUser();
        if (user == null) {
            return List.of();
        }

        List<Depo> accessibleDepos = resolveAccessibleDepos(user);
        if (accessibleDepos.isEmpty()) {
            return List.of();
        }

        List<Long> depoIds = accessibleDepos.stream().map(Depo::getId).toList();
        Set<Long> allowedDepoIds = Set.copyOf(depoIds);
        List<String> currentNotificationIds = depoUrunStokRepository.findByDepo_IdIn(depoIds).stream()
                .filter(dus -> dus.getDepo() != null && dus.getUrun() != null)
                .map(dus -> "critical-" + dus.getDepo().getId() + "-" + dus.getUrun().getId())
                .toList();
        Set<String> acknowledgedIds = new HashSet<>(notificationAckRepository
                .findByUser_IdAndNotificationIdIn(user.getId(), currentNotificationIds)
                .stream()
                .map(NotificationAck::getNotificationId)
                .toList());

        return depoUrunStokRepository.findByDepo_IdIn(depoIds).stream()
                .filter(dus -> dus.getDepo() != null && allowedDepoIds.contains(dus.getDepo().getId()))
                .filter(dus -> dus.getUrun() != null && dus.getUrun().getMinimumStok() != null)
                .filter(dus -> safeInt(dus.getUrun().getMevcutStok()) < safeInt(dus.getUrun().getMinimumStok()))
                .filter(dus -> !acknowledgedIds.contains("critical-" + dus.getDepo().getId() + "-" + dus.getUrun().getId()))
                .sorted(Comparator
                        .comparing((DepoUrunStok dus) -> safeText(dus.getDepo().getDepoAdi()), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(dus -> safeText(dus.getUrun().getUrunAdi()), String.CASE_INSENSITIVE_ORDER))
                .map(this::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    public void acknowledgeNotificationForCurrentUser(String notificationId) {
        if (notificationId == null || notificationId.isBlank()) {
            throw new IllegalArgumentException("notificationId zorunludur.");
        }
        User user = resolveCurrentUser();
        if (user == null) {
            return;
        }
        if (notificationAckRepository.existsByUser_IdAndNotificationId(user.getId(), notificationId.trim())) {
            return;
        }
        NotificationAck ack = new NotificationAck();
        ack.setUser(user);
        ack.setNotificationId(notificationId.trim());
        ack.setAcknowledgedAt(Instant.now());
        notificationAckRepository.save(ack);
    }

    @Transactional
    public void acknowledgeAllCurrentForCurrentUser() {
        List<NotificationDTO> current = getCriticalStockNotificationsForCurrentUser();
        for (NotificationDTO dto : current) {
            acknowledgeNotificationForCurrentUser(dto.getId());
        }
    }

    private List<Depo> resolveAccessibleDepos(User user) {
        if (hasAdminRole()) {
            return depoRepository.findAll();
        }
        if (user.getPersonel() == null) {
            return List.of();
        }
        return depoRepository.findBySorumlu_Id(user.getPersonel().getId());
    }

    private NotificationDTO toDto(DepoUrunStok dus) {
        String depoAdi = dus.getDepo().getDepoAdi() == null || dus.getDepo().getDepoAdi().isBlank()
                ? "Depo #" + dus.getDepo().getId()
                : dus.getDepo().getDepoAdi().trim();
        String urunAdi = dus.getUrun().getUrunAdi() == null || dus.getUrun().getUrunAdi().isBlank()
                ? "Urun #" + dus.getUrun().getId()
                : dus.getUrun().getUrunAdi().trim();

        int mevcut = safeInt(dus.getUrun().getMevcutStok());
        int min = safeInt(dus.getUrun().getMinimumStok());

        NotificationDTO dto = new NotificationDTO();
        dto.setId("critical-" + dus.getDepo().getId() + "-" + dus.getUrun().getId());
        dto.setTitle("Kritik Stok Uyarisi");
        dto.setMessage(urunAdi + " urunu " + depoAdi + " deposunda kritik seviyenin altinda (" + mevcut + "/" + min + ")");
        dto.setType("CRITICAL_STOCK");
        dto.setCreatedAt(Instant.now());
        return dto;
    }

    private User resolveCurrentUser() {
        String username = resolveCurrentUsername();
        if (username == null || username.isBlank()) {
            return null;
        }
        return userRepository.findByUsername(username.toLowerCase(Locale.ROOT)).orElse(null);
    }

    private boolean hasAdminRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            String role = authority.getAuthority();
            if (("ROLE_" + RoleName.ADMIN.name()).equals(role) || RoleName.ADMIN.name().equals(role)) {
                return true;
            }
        }
        return false;
    }

    private static String resolveCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal == null || "anonymousUser".equals(principal)) {
            return null;
        }
        return auth.getName();
    }

    private static int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private static String safeText(String value) {
        return value == null ? "" : value;
    }
}
