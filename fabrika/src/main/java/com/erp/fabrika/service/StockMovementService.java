package com.erp.fabrika.service;

import com.erp.fabrika.dto.StockAdjustmentRequestDto;
import com.erp.fabrika.dto.StokHareketiRequestDto;
import com.erp.fabrika.dto.StokHareketiResponseDto;
import com.erp.fabrika.dto.StockMovementCreateRequestDto;
import com.erp.fabrika.dto.StockMovementResponseDto;
import com.erp.fabrika.dto.TransferRequestDto;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.DepoUrunStok;
import com.erp.fabrika.entity.HareketTipi;
import com.erp.fabrika.entity.Personel;
import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.entity.User;
import com.erp.fabrika.entity.urun;
import com.erp.fabrika.event.CriticalStockDetectedEvent;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.DepoUrunStokRepository;
import com.erp.fabrika.repository.StokHareketiRepository;
import com.erp.fabrika.repository.StokHareketiSpecifications;
import com.erp.fabrika.repository.UrunRepository;
import com.erp.fabrika.repository.UserRepository;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Locale;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class StockMovementService {

    private static final String EXTERNAL_LABEL = "External";
    private static final String TRANSFER_META_PREFIX = "||TRANSFER_META|";

    private final StokHareketiRepository stokHareketiRepository;
    private final StokHareketiService stokHareketiService;
    private final DepoRepository depoRepository;
    private final DepoUrunStokRepository depoUrunStokRepository;
    private final UrunRepository urunRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final ApplicationEventPublisher eventPublisher;

    public StockMovementService(
            StokHareketiRepository stokHareketiRepository,
            StokHareketiService stokHareketiService,
            DepoRepository depoRepository,
            DepoUrunStokRepository depoUrunStokRepository,
            UrunRepository urunRepository,
            UserRepository userRepository,
            AuditLogService auditLogService,
            ApplicationEventPublisher eventPublisher
    ) {
        this.stokHareketiRepository = stokHareketiRepository;
        this.stokHareketiService = stokHareketiService;
        this.depoRepository = depoRepository;
        this.depoUrunStokRepository = depoUrunStokRepository;
        this.urunRepository = urunRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponseDto> search(
            LocalDate startDate,
            LocalDate endDate,
            String movementType,
            Long warehouseId,
            Long productId,
            String createdByUsername
    ) {
        String movementTypeFilter = StringUtils.hasText(movementType) ? movementType.trim() : null;
        String usernameFilter = StringUtils.hasText(createdByUsername) ? createdByUsername.trim() : null;
        Specification<StokHareketi> spec = StokHareketiSpecifications.withGraphAndFilters(
                startDate,
                endDate,
                movementTypeFilter,
                warehouseId,
                productId,
                usernameFilter
        );
        return stokHareketiRepository
                .findAll(spec, Sort.by(Sort.Direction.DESC, "tarih"))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public StockMovementResponseDto create(StockMovementCreateRequestDto body) {
        validateCreate(body);
        String tip = body.getMovementType().trim().toUpperCase();
        if ("IN".equals(tip)) {
            validateDepoKapasitesiGiris(body.getWarehouseId(), body.getQuantity());
            validateUrunGenelStok(body.getProductId(), body.getQuantity());
        }
        StokHareketiRequestDto internal = new StokHareketiRequestDto();
        internal.setUrunId(body.getProductId());
        internal.setDepoId(body.getWarehouseId());
        internal.setHareketTipi(body.getMovementType().trim().toUpperCase());
        internal.setMiktar(body.getQuantity());
        internal.setAciklama(StringUtils.hasText(body.getDescription()) ? body.getDescription().trim() : null);
        internal.setPersonelId(body.getPersonnelId());
        internal.setTedarikId(null);
        internal.setTarih(body.getMovementAt() == null ? new Date() : Date.from(body.getMovementAt()));

        StokHareketiResponseDto saved = stokHareketiService.create(internal);
        StokHareketi entity = stokHareketiRepository.findById(saved.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stok hareketi bulunamadi. id=" + saved.getId()));
        publishCriticalStockEventIfNeeded(body.getProductId(), body.getWarehouseId(), resolveCurrentUsername());
        return toResponse(entity);
    }

    /**
     * Sayım düzeltmesi: ürünün mevcut stok miktarını doğrudan fiziksel miktara set eder.
     */
    @Transactional
    public StockMovementResponseDto adjustStock(StockAdjustmentRequestDto body) {
        validateAdjustment(body);
        urun product = urunRepository.findById(body.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + body.getProductId()));

        int oldQty = product.getMevcutStok() == null ? 0 : product.getMevcutStok();
        int newQty = body.getActualQuantity();
        product.setMevcutStok(newQty);
        urunRepository.save(product);

        StokHareketi hareket = new StokHareketi();
        hareket.setTarih(new Date());
        hareket.setHareketTipi(HareketTipi.SAYIM_DUZELTME.name());
        // Duzeltme kaydinda miktar alanini "set edilen yeni miktar" olarak sakliyoruz.
        hareket.setMiktar(newQty);
        hareket.setUrun(product);
        String reason = body.getReason().trim();
        hareket.setAciklama(
                reason + " (Sayim duzeltme: eski=" + oldQty + ", yeni=" + newQty + ")");
        String username = resolveCurrentUsername();
        hareket.setOlusturanUsername(username);
        if (username != null && !username.isBlank()) {
            userRepository.findByUsername(username).map(User::getPersonel).ifPresent(hareket::setPersonel);
        }

        StokHareketi saved = stokHareketiRepository.save(hareket);
        auditLogService.log(
                "STOCK_ADJUSTMENT",
                "Urun",
                product.getId(),
                "Sayim duzeltme uygulandi. Eski=" + oldQty + ", yeni=" + newQty + ", neden=" + reason);
        publishCriticalStockEventIfNeeded(product.getId(), null, username);
        return toResponse(saved);
    }

    @Transactional
    public List<StockMovementResponseDto> transferStock(TransferRequestDto request) {
        validateTransferRequest(request);
        Long sourceId = request.getSourceWarehouseId();
        Long targetId = request.getTargetWarehouseId();
        Long productId = request.getProductId();
        int qty = request.getQuantity();

        // Deterministic lock ordering prevents deadlocks in concurrent opposite transfers.
        Long firstWarehouseId = Math.min(sourceId, targetId);
        Long secondWarehouseId = Math.max(sourceId, targetId);
        lockWarehouse(firstWarehouseId);
        lockWarehouse(secondWarehouseId);

        urun product = urunRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + productId));
        Depo source = depoRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Kaynak depo bulunamadi. id=" + sourceId));
        Depo target = depoRepository.findById(targetId)
                .orElseThrow(() -> new ResourceNotFoundException("Hedef depo bulunamadi. id=" + targetId));

        DepoUrunStok sourceStock = depoUrunStokRepository.findByDepoIdAndUrunIdForUpdate(sourceId, productId)
                .orElseThrow(() -> new IllegalArgumentException("Kaynak depoda bu urun icin yeterli stok yok. Mevcut: 0, istenen: " + qty));
        int sourceQty = sourceStock.getMiktar() == null ? 0 : sourceStock.getMiktar();
        if (sourceQty < qty) {
            throw new IllegalArgumentException(
                    "Kaynak depoda yeterli stok yok. Mevcut: " + sourceQty + ", istenen: " + qty);
        }

        DepoUrunStok targetStock = depoUrunStokRepository.findByDepoIdAndUrunIdForUpdate(targetId, productId)
                .orElseGet(() -> {
                    DepoUrunStok yeni = new DepoUrunStok();
                    yeni.setDepo(target);
                    yeni.setUrun(product);
                    yeni.setMiktar(0);
                    return yeni;
                });

        sourceStock.setMiktar(sourceQty - qty);
        int targetQty = targetStock.getMiktar() == null ? 0 : targetStock.getMiktar();
        targetStock.setMiktar(targetQty + qty);
        depoUrunStokRepository.save(sourceStock);
        depoUrunStokRepository.save(targetStock);

        String note = StringUtils.hasText(request.getDescription()) ? request.getDescription().trim() : null;
        String transferDescription = appendTransferMeta(note, source, target);
        String username = resolveCurrentUsername();
        User user = username == null || username.isBlank()
                ? null
                : userRepository.findByUsername(username).orElse(null);
        Personel personel = user == null ? null : user.getPersonel();

        StokHareketi out = new StokHareketi();
        out.setTarih(new Date());
        out.setUrun(product);
        out.setDepo(source);
        out.setMiktar(qty);
        out.setHareketTipi(HareketTipi.CIKIS.name());
        out.setAciklama(transferDescription);
        out.setOlusturanUsername(username);
        out.setPersonel(personel);

        StokHareketi in = new StokHareketi();
        in.setTarih(new Date());
        in.setUrun(product);
        in.setDepo(target);
        in.setMiktar(qty);
        in.setHareketTipi(HareketTipi.GIRIS.name());
        in.setAciklama(transferDescription);
        in.setOlusturanUsername(username);
        in.setPersonel(personel);

        List<StokHareketi> saved = stokHareketiRepository.saveAll(List.of(out, in));
        List<StockMovementResponseDto> response = new ArrayList<>();
        for (StokHareketi item : saved) {
            response.add(toResponse(item));
        }
        return response;
    }

    private void validateCreate(StockMovementCreateRequestDto body) {
        if (body == null) {
            throw new IllegalArgumentException("Istek govdesi bos olamaz.");
        }
        if (body.getProductId() == null) {
            throw new IllegalArgumentException("Urun secilmelidir.");
        }
        if (body.getWarehouseId() == null) {
            throw new IllegalArgumentException("Depo secilmelidir.");
        }
        if (!StringUtils.hasText(body.getMovementType())) {
            throw new IllegalArgumentException("Hareket tipi zorunludur (IN veya OUT).");
        }
        String tip = body.getMovementType().trim().toUpperCase();
        if (!"IN".equals(tip) && !"OUT".equals(tip)) {
            throw new IllegalArgumentException("Hareket tipi IN veya OUT olmalidir.");
        }
        if (body.getQuantity() == null || body.getQuantity() <= 0) {
            throw new IllegalArgumentException("Miktar sifirdan buyuk olmalidir.");
        }
    }

    private void validateDepoKapasitesiGiris(Long depoId, int miktar) {
        Depo d = depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
        Integer kap = d.getKapasite();
        if (kap == null || kap <= 0) {
            return;
        }
        long doluluk = depoUrunStokRepository.sumMiktarByDepo_Id(depoId);
        if (doluluk + (long) miktar > kap) {
            throw new IllegalArgumentException(
                    "Depo dolu veya kapasite yetersiz. Kapasite: " + kap + ", mevcut doluluk: " + doluluk + ", eklenmek istenen: " + miktar
            );
        }
    }

    private void validateUrunGenelStok(Long urunId, int miktar) {
        urun u = urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
        int mevcut = u.getMevcutStok() == null ? 0 : u.getMevcutStok();
        if (miktar > mevcut) {
            throw new IllegalArgumentException("Yetersiz genel urun stogu. Mevcut: " + mevcut + ", istenen: " + miktar);
        }
    }

    private StockMovementResponseDto toResponse(StokHareketi entity) {
        StockMovementResponseDto dto = new StockMovementResponseDto();
        dto.setId(entity.getId());
        if (entity.getTarih() != null) {
            dto.setMovementAt(entity.getTarih().toInstant());
        }
        urun u = entity.getUrun();
        if (u != null) {
            dto.setProductId(u.getId());
            dto.setProductName(u.getUrunAdi());
            dto.setProductBarcode(u.getBarkod());
        }
        dto.setMovementType(toApiMovementType(entity.getHareketTipi()));
        dto.setQuantity(entity.getMiktar());
        TransferMeta transferMeta = parseTransferMeta(entity.getAciklama());
        dto.setDescription(stripTransferMeta(entity.getAciklama()));

        Depo depo = entity.getDepo();
        String depoAdi = depo == null ? null : depo.getDepoAdi();
        if (transferMeta != null) {
            dto.setSourceWarehouseName(transferMeta.sourceName);
            dto.setTargetWarehouseName(transferMeta.targetName);
        } else if ("GIRIS".equals(entity.getHareketTipi())) {
            dto.setSourceWarehouseName(EXTERNAL_LABEL);
            dto.setTargetWarehouseName(depoAdi);
        } else if ("CIKIS".equals(entity.getHareketTipi())) {
            dto.setSourceWarehouseName(depoAdi);
            dto.setTargetWarehouseName(EXTERNAL_LABEL);
        } else {
            dto.setSourceWarehouseName(depoAdi);
            dto.setTargetWarehouseName(depoAdi);
        }

        Personel p = entity.getPersonel();
        if (p != null) {
            dto.setCreatedByPersonnelId(p.getId());
            dto.setCreatedByPersonnelName(p.getAdSoyad());
        }
        dto.setCreatedByUsername(entity.getOlusturanUsername());
        if (!StringUtils.hasText(dto.getCreatedByPersonnelName())) {
            dto.setCreatedByPersonnelName(entity.getOlusturanUsername());
        }
        return dto;
    }

    private static String toApiMovementType(String stored) {
        if (HareketTipi.GIRIS.name().equals(stored)) {
            return "IN";
        }
        if (HareketTipi.CIKIS.name().equals(stored)) {
            return "OUT";
        }
        if (HareketTipi.SAYIM_DUZELTME.name().equals(stored)) {
            return "ADJUSTMENT";
        }
        return stored;
    }

    private static void validateAdjustment(StockAdjustmentRequestDto body) {
        if (body == null) {
            throw new IllegalArgumentException("Sayim duzeltme istegi bos olamaz.");
        }
        if (body.getProductId() == null) {
            throw new IllegalArgumentException("Urun secilmelidir.");
        }
        if (body.getActualQuantity() == null || body.getActualQuantity() < 0) {
            throw new IllegalArgumentException("Gercek miktar negatif olamaz.");
        }
        if (!StringUtils.hasText(body.getReason())) {
            throw new IllegalArgumentException("Sayim duzeltme aciklamasi zorunludur.");
        }
    }

    private void validateTransferRequest(TransferRequestDto body) {
        if (body == null) {
            throw new IllegalArgumentException("Transfer istegi bos olamaz.");
        }
        if (body.getProductId() == null) {
            throw new IllegalArgumentException("Urun secilmelidir.");
        }
        if (body.getSourceWarehouseId() == null) {
            throw new IllegalArgumentException("Kaynak depo secilmelidir.");
        }
        if (body.getTargetWarehouseId() == null) {
            throw new IllegalArgumentException("Hedef depo secilmelidir.");
        }
        if (body.getSourceWarehouseId().equals(body.getTargetWarehouseId())) {
            throw new IllegalArgumentException("Kaynak ve hedef depo farkli olmalidir.");
        }
        if (body.getQuantity() == null || body.getQuantity() <= 0) {
            throw new IllegalArgumentException("Miktar sifirdan buyuk olmalidir.");
        }
    }

    private Depo lockWarehouse(Long warehouseId) {
        return depoRepository.findByIdForUpdate(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + warehouseId));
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
        return auth.getName().trim().toLowerCase(Locale.ROOT);
    }

    private static String appendTransferMeta(String userDescription, Depo source, Depo target) {
        String srcName = source.getDepoAdi() == null ? "" : source.getDepoAdi().replace("|", "/");
        String tgtName = target.getDepoAdi() == null ? "" : target.getDepoAdi().replace("|", "/");
        String meta = TRANSFER_META_PREFIX
                + "srcId=" + source.getId()
                + "|srcName=" + srcName
                + "|tgtId=" + target.getId()
                + "|tgtName=" + tgtName;
        if (!StringUtils.hasText(userDescription)) {
            return meta;
        }
        return userDescription.trim() + " " + meta;
    }

    private static String stripTransferMeta(String description) {
        if (!StringUtils.hasText(description)) {
            return null;
        }
        int idx = description.indexOf(TRANSFER_META_PREFIX);
        if (idx < 0) {
            return description;
        }
        String cleaned = description.substring(0, idx).trim();
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static TransferMeta parseTransferMeta(String description) {
        if (!StringUtils.hasText(description)) {
            return null;
        }
        int idx = description.indexOf(TRANSFER_META_PREFIX);
        if (idx < 0) {
            return null;
        }
        String raw = description.substring(idx + TRANSFER_META_PREFIX.length());
        String srcName = null;
        String tgtName = null;
        for (String part : raw.split("\\|")) {
            if (part.startsWith("srcName=")) {
                srcName = part.substring("srcName=".length());
            } else if (part.startsWith("tgtName=")) {
                tgtName = part.substring("tgtName=".length());
            }
        }
        if (!StringUtils.hasText(srcName) || !StringUtils.hasText(tgtName)) {
            return null;
        }
        return new TransferMeta(srcName, tgtName);
    }

    private static final class TransferMeta {
        private final String sourceName;
        private final String targetName;

        private TransferMeta(String sourceName, String targetName) {
            this.sourceName = sourceName;
            this.targetName = targetName;
        }
    }

    private void publishCriticalStockEventIfNeeded(Long productId, Long warehouseId, String triggeredBy) {
        urun product = urunRepository.findById(productId).orElse(null);
        if (product == null || product.getMinimumStok() == null) {
            return;
        }
        int minimum = product.getMinimumStok();
        int current;
        if (warehouseId != null) {
            current = depoUrunStokRepository.findByDepoIdAndUrunId(warehouseId, productId)
                    .map(dus -> dus.getMiktar() == null ? 0 : dus.getMiktar())
                    .orElse(0);
        } else {
            current = product.getMevcutStok() == null ? 0 : product.getMevcutStok();
        }
        if (current >= minimum) {
            return;
        }
        eventPublisher.publishEvent(new CriticalStockDetectedEvent(
                productId,
                warehouseId,
                current,
                minimum,
                triggeredBy,
                Instant.now()));
    }
}
