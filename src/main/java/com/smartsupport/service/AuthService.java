package com.smartsupport.service;

import com.smartsupport.dto.request.LoginRequest;
import com.smartsupport.dto.request.RegisterRequest;
import com.smartsupport.dto.response.AuthResponse;
import com.smartsupport.dto.response.UserResponse;
import com.smartsupport.entity.User;
import com.smartsupport.enums.Role;
import com.smartsupport.exception.BusinessRuleException;
import com.smartsupport.repository.UserRepository;
import com.smartsupport.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessRuleException("Password must not exceed 72 UTF-8 bytes.");
        }
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new DataIntegrityViolationException("Email already registered");
        }

        User user = new User();
        user.setName(request.name().strip());
        user.setEmail(email);
        user.setRole(Role.CUSTOMER);
        user.setPassword(passwordEncoder.encode(request.password()));

        // The unique email constraint also covers concurrent registrations.
        User saved = userRepository.saveAndFlush(user);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getRole(),
                saved.getCreatedAt(), saved.getUpdatedAt());
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        return jwtService.generateToken(authentication);
    }
}
