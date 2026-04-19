package com.erp.fabrika.service;

import com.erp.fabrika.dto.StokHareketiRequestDto;
import com.erp.fabrika.dto.StokHareketiResponseDto;
import com.erp.fabrika.dto.StockMovementCreateRequestDto;
import com.erp.fabrika.dto.StockMovementResponseDto;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.Personel;
import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.entity.urun;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.DepoUrunStokRepository;
import com.erp.fabrika.repository.StokHareketiRepository;
import com.erp.fabrika.repository.StokHareketiSpecifications;
import com.erp.fabrika.repository.UrunRepository;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class StockMovementService {

    private static final String EXTERNAL_LABEL = "External";

    private final StokHareketiRepository stokHareketiRepository;
    private final StokHareketiService stokHareketiService;
    private final DepoRepository depoRepository;
    private final DepoUrunStokRepository depoUrunStokRepository;
    private final UrunRepository urunRepository;

    public StockMovementService(
            StokHareketiRepository stokHareketiRepository,
            StokHareketiService stokHareketiService,
            DepoRepository depoRepository,
            DepoUrunStokRepository depoUrunStokRepository,
            UrunRepository urunRepository
    ) {
        this.stokHareketiRepository = stokHareketiRepository;
        this.stokHareketiService = stokHareketiService;
        this.depoRepository = depoRepository;
        this.depoUrunStokRepository = depoUrunStokRepository;
        this.urunRepository = urunRepository;
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponseDto> search(
            LocalDate startDate,
            LocalDate endDate,
            String movementType,
            Long warehouseId,
            Long productId
    ) {
        String movementTypeFilter = StringUtils.hasText(movementType) ? movementType.trim() : null;
        Specification<StokHareketi> spec = StokHareketiSpecifications.withGraphAndFilters(
                startDate,
                endDate,
                movementTypeFilter,
                warehouseId,
                productId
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
        return toResponse(entity);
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
        dto.setDescription(entity.getAciklama());

        Depo depo = entity.getDepo();
        String depoAdi = depo == null ? null : depo.getDepoAdi();
        if ("GIRIS".equals(entity.getHareketTipi())) {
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
        return dto;
    }

    private static String toApiMovementType(String stored) {
        if ("GIRIS".equals(stored)) {
            return "IN";
        }
        if ("CIKIS".equals(stored)) {
            return "OUT";
        }
        return stored;
    }
}
