package com.splitwise.repository;

import com.splitwise.model.User;

import java.util.Collection;
import java.util.Optional;

public interface UserRepository {
    User save(User user);

    Optional<User> findById(String id);

    Optional<User> findByEmail(String email);

    Collection<User> findAll();
}
