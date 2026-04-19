package com.erp.fabrika.config;

import com.erp.fabrika.entity.Personel;
import com.erp.fabrika.repository.PersonelRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class PersonelBootstrap implements CommandLineRunner {

    private final PersonelRepository personelRepository;

    public PersonelBootstrap(PersonelRepository personelRepository) {
        this.personelRepository = personelRepository;
    }

    @Override
    public void run(String... args) {
        if (personelRepository.count() > 0) {
            return;
        }
        String[] ornekIsimler = {"John Smith", "Alice Brown", "Mehmet Yılmaz", "Ayşe Kaya"};
        for (String ad : ornekIsimler) {
            Personel p = new Personel();
            p.setAdSoyad(ad);
            personelRepository.save(p);
        }
    }
}
