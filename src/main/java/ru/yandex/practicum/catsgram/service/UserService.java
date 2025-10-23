// src/main/java/ru/yandex/practicum/catsgram/service/UserService.java
package ru.yandex.practicum.catsgram.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final Map<Long, User> users = new HashMap<>();

    public Collection<User> findAll() {
        return users.values();
    }

    public User findById(Long id) {
        User user = users.get(id);
        if (user == null) {
            throw new NotFoundException("User с id = " + id + " не найден");
        }
        return user;
    }

    public User create(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ConditionsNotMetException("Имейл должен быть указан");
        }
        if (existsByEmail(user.getEmail())) {
            throw new DuplicatedDataException("Этот имейл уже используется");
        }

        user.setId(getNextId());
        user.setRegistrationDate(Instant.now());
        users.put(user.getId(), user);
        return user;
    }

    public User update(User newUser) {
        if (newUser.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }
        User old = users.get(newUser.getId());
        if (old == null) {
            throw new NotFoundException("User с id = " + newUser.getId() + " не найден");
        }

        // email (проверка уникальности при изменении)
        if (newUser.getEmail() != null) {
            String email = newUser.getEmail();
            if (!email.equals(old.getEmail()) && existsByEmail(email)) {
                throw new DuplicatedDataException("Этот имейл уже используется");
            }
            old.setEmail(email);
        }

        if (newUser.getUsername() != null) {
            old.setUsername(newUser.getUsername());
        }
        if (newUser.getPassword() != null) {
            old.setPassword(newUser.getPassword());
        }

        return old;
    }

    private boolean existsByEmail(String email) {
        return users.values().stream().anyMatch(u -> email.equals(u.getEmail()));
    }

    private long getNextId() {
        long currentMaxId = users.keySet().stream().mapToLong(id -> id).max().orElse(0);
        return currentMaxId + 1;
    }
}
