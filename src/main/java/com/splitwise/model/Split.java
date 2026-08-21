package com.splitwise.model;

import java.util.Objects;

/** One participant's share of an expense. */
public final class Split {

    private final String userId;
    private final Money amount;

    public Split(String userId, Money amount) {
        this.userId = Objects.requireNonNull(userId);
        this.amount = Objects.requireNonNull(amount);
        if (amount.isNegative()) {
            throw new IllegalArgumentException("Split amount cannot be negative");
        }
    }

    public String getUserId() {
        return userId;
    }

    public Money getAmount() {
        return amount;
    }
}
