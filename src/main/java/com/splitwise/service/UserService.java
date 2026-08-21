package com.splitwise.service;

import com.splitwise.exception.SplitwiseException;
import com.splitwise.exception.UserNotFoundException;
import com.splitwise.model.User;
import com.splitwise.repository.UserRepository;

import java.util.Collection;
import java.util.UUID;

public final class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User register(String name, String email) {
        users.findByEmail(email).ifPresent(existing -> {
            throw new SplitwiseException("Email already registered: " + email);
        });
        User user = new User(UUID.randomUUID().toString(), name, email);
        return users.save(user);
    }

    public User get(String userId) {
        return users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    public Collection<User> list() {
        return users.findAll();
    }
}
