package com.renoxa.service;

import com.renoxa.model.User;
import com.renoxa.repository.UserRepository;
import com.renoxa.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authManager;

    public User register(String username, String email,
            String password, String fullName) {

        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException(
                "Username already taken: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException(
                "Email already registered: " + email);
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .fullName(fullName)
                .platformId("Renoxa-TheRjHub-100" + (1000 + userRepository.count()))
                .status(User.UserStatus.OFFLINE)
                .build();

        return userRepository.save(user);
    }

    public String login(String identifier, String password) {
        // Find user by username OR platformId
        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByPlatformId(identifier)
                        .orElseThrow(() -> new RuntimeException("User not found")));

        Authentication auth = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                user.getUsername(), password));

        if (auth.isAuthenticated()) {
            user.setStatus(User.UserStatus.ONLINE);
            userRepository.save(user);
            return jwtUtil.generateToken(user.getUsername());
        }
        throw new RuntimeException("Invalid credentials");
    }

    public User updateProfile(String username, String fullName, String bio, String statusMessage) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (fullName != null) user.setFullName(fullName);
        if (bio != null) user.setBio(bio);
        if (statusMessage != null) user.setStatusMessage(statusMessage);
        
        return userRepository.save(user);
    }

    public void logout(String username) {
        userRepository.findByUsername(username)
            .ifPresent(user -> {
                user.setStatus(User.UserStatus.OFFLINE);
                userRepository.save(user);
            });
    }
}
