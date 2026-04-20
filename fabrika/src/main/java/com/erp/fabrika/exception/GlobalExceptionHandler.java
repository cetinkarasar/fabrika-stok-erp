package com.erp.fabrika.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Bulunamayan kaynak hatalarını HTTP 404 ve mesaj gövdesiyle döner.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Geçersiz argüman (iş kuralı / doğrulama) hatalarını HTTP 400 ile döner.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // Bean doğrulama (@Valid) alan hatalarını HTTP 400 ve ilk alan mesajıyla döner.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "Gecersiz istek."
                : ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    // Statik dosya veya URL bulunamadiginda (yanlis Swagger yolu vb.); genel Exception'a dusup 500 donmesin.
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // JSON govde okunamadiginda (tip uyumsuzlugu, eksik alan).
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadable(HttpMessageNotReadableException ex) {
        log.debug("Gecersiz istek govdesi: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, "Istek govdesi gecersiz veya beklenen formatta degil.");
    }

    // Unique / FK / not-null ihlali (ornegin cift depo-urun satiri denemesi).
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Veri tabani kisiti: {}", ex.getMostSpecificCause().getMessage());
        return buildResponse(HttpStatus.CONFLICT, "Veri tabani kisiti: kayit zaten var veya bagli kayit koparilamaz.");
    }

    // Postgres kapali / baglanti reddi vb.; istemciye anlasilir mesaj (login dahil tum API).
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> handleDataAccess(DataAccessException ex) {
        log.error("Veritabani erisim hatasi", ex);
        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Veritabanina baglanilamiyor. Postgres calisiyor mu? (fabrika klasorunde: docker compose up -d, JDBC port 5435.)"
        );
    }

    // Login / kimlik dogrulama (yanlis sifre, kullanici yok vb.) — onceki davranis 500 "Beklenmeyen hata" idi.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthentication(AuthenticationException ex) {
        log.warn("Kimlik dogrulama basarisiz: {}", ex.getMessage());
        return buildResponse(HttpStatus.UNAUTHORIZED, "Kullanici adi veya sifre hatali.");
    }

    // Yakalanmamış tüm istisnalar için genel HTTP 500 cevabı üretir (detay sızdırmadan).
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("Beklenmeyen hata", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen bir hata olustu.");
    }

    // Ortak JSON hata gövdesini (timestamp, status, error, message) oluşturur.
    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
