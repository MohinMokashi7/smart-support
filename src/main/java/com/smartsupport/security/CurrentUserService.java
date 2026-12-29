package com.smartsupport.security;

import com.smartsupport.entity.User;
import com.smartsupport.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken
                || !StringUtils.hasText(auth.getName())) {
            throw new AuthenticationCredentialsNotFoundException("Authentication required");
        }

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Account unavailable"));

        String expected = "ROLE_" + user.getRole().name();
        if (auth.getAuthorities().size() != 1
                || auth.getAuthorities().stream().noneMatch(a -> expected.equals(a.getAuthority()))) {
            throw new AccessDeniedException("Account role has changed");
        }
        return user;
    }
}
