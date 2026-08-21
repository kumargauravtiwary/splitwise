package com.splitwise.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class Group {

    private final String id;
    private final String name;
    private final Set<String> memberIds = new LinkedHashSet<>();

    public Group(String id, String name, Set<String> memberIds) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.memberIds.addAll(memberIds);
        if (this.memberIds.size() < 2) {
            throw new IllegalArgumentException("A group needs at least 2 members");
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<String> getMemberIds() {
        return Collections.unmodifiableSet(memberIds);
    }

    public boolean hasMember(String userId) {
        return memberIds.contains(userId);
    }

    public void addMember(String userId) {
        memberIds.add(Objects.requireNonNull(userId));
    }
}
