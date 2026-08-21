package com.splitwise.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Expense {

    private final String id;
    private final String description;
    private final Money amount;
    private final String paidByUserId;
    private final SplitType splitType;
    private final List<Split> splits;
    private final String groupId;
    private final Instant createdAt;

    public Expense(
            String id,
            String description,
            Money amount,
            String paidByUserId,
            SplitType splitType,
            List<Split> splits,
            String groupId
    ) {
        this.id = Objects.requireNonNull(id);
        this.description = Objects.requireNonNull(description);
        this.amount = Objects.requireNonNull(amount);
        this.paidByUserId = Objects.requireNonNull(paidByUserId);
        this.splitType = Objects.requireNonNull(splitType);
        this.splits = List.copyOf(splits);
        this.groupId = groupId;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public Money getAmount() {
        return amount;
    }

    public String getPaidByUserId() {
        return paidByUserId;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public List<Split> getSplits() {
        return splits;
    }

    public Optional<String> getGroupId() {
        return Optional.ofNullable(groupId);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
