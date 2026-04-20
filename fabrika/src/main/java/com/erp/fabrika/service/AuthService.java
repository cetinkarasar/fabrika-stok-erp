package com.erp.fabrika.service;

import com.erp.fabrika.dto.AuthResponse;
import com.erp.fabrika.dto.LoginRequest;
import com.erp.fabrika.dto.RegisterRequest;
import com.erp.fabrika.entity.Role;
import com.erp.fabrika.entity.RoleName;
import com.erp.fabrika.entity.User;
import com.erp.fabrika.repository.RoleRepository;
import com.erp.fabrika.repository.UserRepository;
import com.erp.fabrika.security.JwtService;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        String username = normalizeUsername(request.getUsername());
        String password = request.getPassword() == null ? "" : request.getPassword().trim();
        Authentication authentication =
                authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        Object authPrincipal = authentication.getPrincipal();
        if (!(authPrincipal instanceof UserDetails)) {
            throw new IllegalStateException("Kimlik dogrulama sonucu UserDetails bekleniyordu.");
        }
        UserDetails authenticatedUser = (UserDetails) authPrincipal;
        String token = jwtService.generateToken(authenticatedUser);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs());
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = normalizeUsername(request.getUsername());
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Bu kullanici adi zaten kullaniliyor.");
        }
        Set<Role> roles = new HashSet<>();
        for (RoleName roleName : request.getRoles()) {
            Role role = roleRepository
                    .findByName(roleName)
                    .orElseThrow(() -> new IllegalStateException("Rol bulunamadi: " + roleName));
            roles.add(role);
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(roles);
        userRepository.save(user);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs());
    }

    private static String normalizeUsername(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.length() >= 2 && ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'")))) {
            s = s.substring(1, s.length() - 1).trim();
        }
        return s;
    }
}
