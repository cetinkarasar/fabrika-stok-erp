package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Personel;
import com.erp.fabrika.repository.PersonelRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sorumlular")
public class SorumluController {

    private final PersonelRepository personelRepository;

    public SorumluController(PersonelRepository personelRepository) {
        this.personelRepository = personelRepository;
    }

    @GetMapping
    public List<Personel> listele() {
        return personelRepository.findAll();
    }
}
