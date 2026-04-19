package com.erp.fabrika.config;

import com.erp.fabrika.entity.Personel;
import com.erp.fabrika.entity.Role;
import com.erp.fabrika.entity.RoleName;
import com.erp.fabrika.entity.User;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.PersonelRepository;
import com.erp.fabrika.repository.RoleRepository;
import com.erp.fabrika.repository.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Yerel gelistirmede ornek depo sorumlusu kullanicisi ve ilk bos depoya personel baglantisı.
 * Uretimde {@code app.bootstrap.depo-sorumlu.enabled=false} tutun.
 */
@Component
@Order(50_000)
@RequiredArgsConstructor
public class DepoSorumluUserBootstrap implements CommandLineRunner {

    private final PersonelRepository personelRepository;
    private final DepoRepository depoRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.depo-sorumlu.enabled:false}")
    private boolean enabled;

    @Value("${app.bootstrap.depo-sorumlu.username:depo_sorumlu}")
    private String username;

    @Value("${app.bootstrap.depo-sorumlu.password:depo123}")
    private String password;

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        String u = username != null ? username.trim() : "";
        if (u.isEmpty() || userRepository.existsByUsername(u)) {
            return;
        }
        Personel personel = personelRepository.findAll().stream().findFirst().orElse(null);
        if (personel == null) {
            return;
        }
        Role depoRole =
                roleRepository.findByName(RoleName.DEPO_SORUMLUSU).orElse(null);
        if (depoRole == null) {
            return;
        }
        User user = new User();
        user.setUsername(u);
        user.setPassword(passwordEncoder.encode(password != null ? password : ""));
        user.setRoles(Set.of(depoRole));
        user.setPersonel(personel);
        userRepository.save(user);

        depoRepository.findAll().stream()
                .filter(d -> d.getSorumlu() == null)
                .findFirst()
                .ifPresent(d -> {
                    d.setSorumlu(personel);
                    depoRepository.save(d);
                });
    }
}
