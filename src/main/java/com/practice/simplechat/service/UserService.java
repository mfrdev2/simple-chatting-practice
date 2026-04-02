package com.practice.simplechat.service;

import com.practice.simplechat.document.UserDocument;
import com.practice.simplechat.dto.UserDto;
import com.practice.simplechat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Registers a new user, or returns the existing one if username is already taken.
     */
    public UserDto register(String username) {
        return userRepository.findByUsername(username)
                .map(u -> toDto(u))
                .orElseGet(() -> {
                    UserDocument saved = userRepository.save(
                            UserDocument.builder()
                                    .username(username)
                                    .createdAt(LocalDateTime.now())
                                    .build()
                    );
                    log.info("Registered new user: {}", username);
                    return toDto(saved);
                });
    }

    public List<UserDto> getAllUsers() {
        return StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .map(this::toDto)
                .toList();
    }

    public UserDto getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::toDto)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    private UserDto toDto(UserDocument doc) {
        return UserDto.builder()
                .id(doc.getId())
                .username(doc.getUsername())
                .build();
    }
}
