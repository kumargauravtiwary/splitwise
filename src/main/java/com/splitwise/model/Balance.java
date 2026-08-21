package com.splitwise.model;

import java.util.Objects;

/** Directed debt: {@code fromUserId} owes {@code toUserId} {@code amount}. */
public final class Balance {

    private final String fromUserId;
    private final String toUserId;
    private final Money amount;

    public Balance(String fromUserId, String toUserId, Money amount) {
        this.fromUserId = Objects.requireNonNull(fromUserId);
        this.toUserId = Objects.requireNonNull(toUserId);
        this.amount = Objects.requireNonNull(amount);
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
}
