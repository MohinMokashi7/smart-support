package com.smartsupport.security;

import com.smartsupport.dto.response.AuthResponse;
import com.smartsupport.enums.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final String issuer;
    private final String audience;
    private final long expiration;

    public JwtService(JwtEncoder encoder, @Value("${app.jwt.issuer}") String issuer,
                      @Value("${app.jwt.audience}") String audience,
                      @Value("${app.jwt.expiration}") long expiration) {
        this.encoder = encoder;
        this.issuer = issuer;
        this.audience = audience;
        this.expiration = expiration;
    }

    public AuthResponse generateToken(Authentication authentication) {
        if (!authentication.isAuthenticated() || authentication.getName().isBlank()) {
            throw new BadCredentialsException("Authentication required");
        }
        Role role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> Role.valueOf(authority.substring(5)))
                .findFirst()
                .orElseThrow(() -> new BadCredentialsException("Missing role"));

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(authentication.getName())
                .claim("role", role.name())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .issuer(issuer)
                .audience(List.of(audience))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthResponse(token, "Bearer", expiration);
    }
}
