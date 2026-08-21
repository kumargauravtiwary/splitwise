package com.splitwise.service;

import com.splitwise.exception.GroupNotFoundException;
import com.splitwise.exception.SplitwiseException;
import com.splitwise.model.Group;
import com.splitwise.repository.GroupRepository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class GroupService {

    private final GroupRepository groups;
    private final UserService userService;

    public GroupService(GroupRepository groups, UserService userService) {
        this.groups = groups;
        this.userService = userService;
    }

    public Group create(String name, List<String> memberIds) {
        Set<String> members = new LinkedHashSet<>(memberIds);
        for (String memberId : members) {
            userService.get(memberId);
        }
        Group group = new Group(UUID.randomUUID().toString(), name, members);
        return groups.save(group);
    }

    public Group get(String groupId) {
        return groups.findById(groupId).orElseThrow(() -> new GroupNotFoundException(groupId));
    }

    public Group addMember(String groupId, String userId) {
        Group group = get(groupId);
        userService.get(userId);
        if (group.hasMember(userId)) {
            throw new SplitwiseException("User already in group: " + userId);
        }
        group.addMember(userId);
        return groups.save(group);
    }
}
