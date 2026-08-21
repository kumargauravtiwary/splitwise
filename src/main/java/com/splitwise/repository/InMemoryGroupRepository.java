package com.splitwise.repository;

import com.splitwise.model.Group;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryGroupRepository implements GroupRepository {

    private final Map<String, Group> byId = new LinkedHashMap<>();

    @Override
    public Group save(Group group) {
        byId.put(group.getId(), group);
        return group;
    }

    @Override
    public Optional<Group> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public Collection<Group> findAll() {
        return byId.values();
    }
}
