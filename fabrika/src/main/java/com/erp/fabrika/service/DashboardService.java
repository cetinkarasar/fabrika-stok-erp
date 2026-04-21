package com.erp.fabrika.service;

import com.erp.fabrika.dto.AdminDashboardDTO;
import com.erp.fabrika.dto.AuditActivityDto;
import com.erp.fabrika.dto.DepoDashboardDTO;
import com.erp.fabrika.dto.StockTrendDto;
import com.erp.fabrika.dto.StokHareketiDashboardItemDto;
import com.erp.fabrika.entity.AuditLog;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.entity.User;
import com.erp.fabrika.repository.AuditLogRepository;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.DepoUrunStokRepository;
import com.erp.fabrika.repository.StokHareketiRepository;
import com.erp.fabrika.repository.UrunRepository;
import com.erp.fabrika.repository.UserRepository;
import java.util.LinkedHashMap;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UrunRepository urunRepository;
    private final DepoRepository depoRepository;
    private final DepoUrunStokRepository depoUrunStokRepository;
    private final AuditLogRepository auditLogRepository;
    private final StokHareketiRepository stokHareketiRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public AdminDashboardDTO getAdminSummary() {
        AdminDashboardDTO dto = new AdminDashboardDTO();
        Double total = depoUrunStokRepository.sumTotalStockValueInDepots();
        dto.setTotalStockValue(total != null ? total : 0.0);
        dto.setLowStockWarningCount(urunRepository.countBelowMinimumStock());
        dto.setLowStockProductNames(
                urunRepository.findUrunAdiBelowMinimumStock().stream()
                        .map(n -> (n == null || n.isBlank()) ? "Adsız ürün" : n.trim())
                        .collect(Collectors.toList()));
        dto.setWarehouseOccupancy(buildWarehouseOccupancyForDepos(depoRepository.findAll()));
        dto.setRecentUserActions(
                auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5)).stream()
                        .map(this::toAuditDto)
                        .collect(Collectors.toList()));
        return dto;
    }

    @Transactional(readOnly = true)
    public DepoDashboardDTO getDepoSorumlusuSummary(String username) {
        DepoDashboardDTO dto = new DepoDashboardDTO();
        User user = userRepository.findByUsername(username).orElse(null);
        List<Depo> assigned =
                user != null && user.getPersonel() != null
                        ? depoRepository.findBySorumlu_Id(user.getPersonel().getId())
                        : List.of();

        List<Long> depoIds = assigned.stream().map(Depo::getId).collect(Collectors.toList());
        if (depoIds.isEmpty()) {
            dto.setPendingTasksCount(0);
        } else {
            dto.setPendingTasksCount(stokHareketiRepository.countByOnayBekleniyorTrueAndDepo_IdIn(depoIds));
        }

        dto.setMyRecentActions(
                stokHareketiRepository
                        .findByOlusturanUsernameOrderByTarihDesc(username, PageRequest.of(0, 5))
                        .stream()
                        .map(this::toStokItemDto)
                        .collect(Collectors.toList()));

        dto.setAssignedWarehouseStatus(buildWarehouseOccupancyForDepos(assigned));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<StockTrendDto> getStockTrendsLast7Days() {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6);
        ZoneId zone = ZoneId.systemDefault();

        Map<LocalDate, StockTrendDto> byDate = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            StockTrendDto dto = new StockTrendDto();
            dto.setDate(date);
            dto.setInQuantity(0);
            dto.setOutQuantity(0);
            byDate.put(date, dto);
        }

        Date fromInclusive = Date.from(startDate.atStartOfDay(zone).toInstant());
        List<Object[]> rows = stokHareketiRepository.aggregateDailyInOutSince(fromInclusive);
        for (Object[] row : rows) {
            LocalDate date = toLocalDate(row[0], zone);
            if (date == null || !byDate.containsKey(date)) {
                continue;
            }
            String tip = row[1] == null ? "" : row[1].toString();
            int qty = row[2] == null ? 0 : ((Number) row[2]).intValue();
            StockTrendDto dto = byDate.get(date);
            if ("GIRIS".equals(tip)) {
                dto.setInQuantity(dto.getInQuantity() + qty);
            } else if ("CIKIS".equals(tip)) {
                dto.setOutQuantity(dto.getOutQuantity() + qty);
            }
        }
        return byDate.values().stream().toList();
    }

    private Map<String, Double> buildWarehouseOccupancyForDepos(List<Depo> depos) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (Depo d : depos) {
            String key = depotLabel(d);
            map.put(key, occupancyRatio(d));
        }
        return map;
    }

    private static LocalDate toLocalDate(Object raw, ZoneId zone) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        if (raw instanceof java.sql.Timestamp ts) {
            return ts.toInstant().atZone(zone).toLocalDate();
        }
        if (raw instanceof java.util.Date date) {
            return date.toInstant().atZone(zone).toLocalDate();
        }
        return LocalDate.parse(raw.toString());
    }

    private static String depotLabel(Depo d) {
        String name = d.getDepoAdi() != null && !d.getDepoAdi().isBlank() ? d.getDepoAdi() : "Depo";
        return name + " [" + d.getId() + "]";
    }

    /** 0.0 - 1.0 arasi doluluk: toplam depo_urun_stok.miktar / depo.kapasite */
    private double occupancyRatio(Depo depo) {
        long used = depoUrunStokRepository.sumMiktarByDepo_Id(depo.getId());
        Integer cap = depo.getKapasite();
        if (cap == null || cap <= 0) {
            return 0.0;
        }
        return Math.min(1.0, used / (double) cap);
    }

    private AuditActivityDto toAuditDto(AuditLog log) {
        AuditActivityDto dto = new AuditActivityDto();
        dto.setId(log.getId());
        dto.setActor(log.getActor());
        dto.setAction(log.getAction());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setDetail(log.getDetail());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }

    private StokHareketiDashboardItemDto toStokItemDto(StokHareketi h) {
        StokHareketiDashboardItemDto dto = new StokHareketiDashboardItemDto();
        dto.setId(h.getId());
        dto.setTarih(h.getTarih());
        dto.setMiktar(h.getMiktar());
        dto.setHareketTipi(h.getHareketTipi());
        dto.setAciklama(h.getAciklama());
        dto.setUrunAdi(h.getUrun() != null ? h.getUrun().getUrunAdi() : null);
        dto.setDepoAdi(h.getDepo() != null ? h.getDepo().getDepoAdi() : null);
        return dto;
    }
}
