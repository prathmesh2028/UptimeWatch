package com.uptimewatch.repository;

import com.uptimewatch.entity.User;
import java.util.Optional;
import java.util.UUID;

public interface UserStore {
    User save(User user);
    Optional<User> findByEmail(String email);
    Optional<User> findById(UUID id);
    boolean existsByEmail(String email);
}
