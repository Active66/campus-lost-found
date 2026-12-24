package com.campus.lostfound.service.impl;

import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.UserRole;
import com.campus.lostfound.repository.AppUserRepository;
import com.campus.lostfound.security.PasswordHasher;
import com.campus.lostfound.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppUserServiceImpl implements AppUserService {

    private final AppUserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @Override
    @Transactional
    public AppUser register(String username, String password, String displayName) {
        String cleanUsername = username.trim();
        if (userRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("DUPLICATE_USERNAME");
        }
        String cleanName = displayName == null || displayName.isBlank() ? cleanUsername : displayName.trim();
        AppUser user = AppUser.builder()
                .username(cleanUsername)
                .passwordHash(passwordHasher.hash(password))
                .displayName(cleanName)
                .role(UserRole.USER)
                .build();
        return userRepository.save(user);
    }

    @Override
    public Optional<AppUser> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<AppUser> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public boolean checkPassword(AppUser user, String rawPassword) {
        return passwordHasher.matches(rawPassword, user.getPasswordHash());
    }

    @Override
    public List<AppUser> listAll() {
        return userRepository.findAllByOrderByIdAsc();
    }

    @Override
    @Transactional
    public AppUser toggleRole(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setRole(user.isAdmin() ? UserRole.USER : UserRole.ADMIN);
        return userRepository.save(user);
    }
}
