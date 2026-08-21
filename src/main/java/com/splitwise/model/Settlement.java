package com.splitwise.model;

import java.time.Instant;
import java.util.Objects;

public final class Settlement {

    private final String id;
    private final String fromUserId;
    private final String toUserId;
    private final Money amount;
    private final Instant createdAt;

    public Settlement(String id, String fromUserId, String toUserId, Money amount) {
        this.id = Objects.requireNonNull(id);
        this.fromUserId = Objects.requireNonNull(fromUserId);
        this.toUserId = Objects.requireNonNull(toUserId);
        this.amount = Objects.requireNonNull(amount);
        this.createdAt = Instant.now();
        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException("Cannot settle with yourself");
        }
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Settlement amount must be positive");
        }
    }

    public String getId() {
        return id;
    }

    public String getFromUserId() {
        return fromUserId;
    }

    public String getToUserId() {
        return toUserId;
    }

    public Money getAmount() {
        return amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
