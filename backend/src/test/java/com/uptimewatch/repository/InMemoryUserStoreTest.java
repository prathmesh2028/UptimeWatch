package com.uptimewatch.repository;

import com.uptimewatch.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryUserStoreTest {

    private InMemoryUserStore userStore;
    private User testUser;

    @BeforeEach
    void setUp() {
        userStore = new InMemoryUserStore();
        testUser = User.create("Test User", "test@example.com", "$2a$10$encodedPasswordHash");
    }

    @Test
    void testSaveUser() {
        User savedUser = userStore.save(testUser);
        assertNotNull(savedUser);
        assertEquals(testUser.getId(), savedUser.getId());
    }

    @Test
    void testFindByEmail() {
        userStore.save(testUser);
        Optional<User> foundUser = userStore.findByEmail("test@example.com");
        assertTrue(foundUser.isPresent());
        assertEquals(testUser.getEmail(), foundUser.get().getEmail());
    }

    @Test
    void testFindByEmailCaseInsensitive() {
        userStore.save(testUser);
        Optional<User> foundUser = userStore.findByEmail("TEST@EXAMPLE.COM");
        assertTrue(foundUser.isPresent());
    }

    @Test
    void testFindByEmailNotFound() {
        Optional<User> foundUser = userStore.findByEmail("nonexistent@example.com");
        assertFalse(foundUser.isPresent());
    }

    @Test
    void testFindById() {
        userStore.save(testUser);
        Optional<User> foundUser = userStore.findById(testUser.getId());
        assertTrue(foundUser.isPresent());
        assertEquals(testUser.getId(), foundUser.get().getId());
    }

    @Test
    void testFindByIdNotFound() {
        Optional<User> foundUser = userStore.findById(UUID.randomUUID());
        assertFalse(foundUser.isPresent());
    }

    @Test
    void testExistsByEmail() {
        userStore.save(testUser);
        assertTrue(userStore.existsByEmail("test@example.com"));
    }

    @Test
    void testExistsByEmailCaseInsensitive() {
        userStore.save(testUser);
        assertTrue(userStore.existsByEmail("TEST@EXAMPLE.COM"));
    }

    @Test
    void testExistsByEmailFalse() {
        assertFalse(userStore.existsByEmail("nonexistent@example.com"));
    }
}
