package com.splitwise.repository;

import com.splitwise.model.Group;

import java.util.Collection;
import java.util.Optional;

public interface GroupRepository {
    Group save(Group group);

    Optional<Group> findById(String id);

    Collection<Group> findAll();
}
