package com.erp.fabrika.exception;

public class ResourceNotFoundException extends RuntimeException {

    // İstemciye iletilecek açıklama mesajıyla 404 senaryosu için çalışma zamanı istisnası oluşturur.
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
