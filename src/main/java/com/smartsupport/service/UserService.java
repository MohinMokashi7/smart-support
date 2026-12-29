package com.smartsupport.service;

import com.smartsupport.dto.response.UserResponse;
import com.smartsupport.entity.User;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.UserRepository;
import com.smartsupport.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @PreAuthorize("isAuthenticated()")
    public UserResponse getCurrentUser() {
        return toResponse(currentUserService.getCurrentUser());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(Long id) {
        currentUserService.getCurrentUser();
        return toResponse(requireUser(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserByEmail(String email) {
        currentUserService.getCurrentUser();
        return userRepository.findByEmail(email)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for this email"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        currentUserService.getCurrentUser();
        return userRepository.findAll(pageable).map(this::toResponse);
    }

    User requireUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}
