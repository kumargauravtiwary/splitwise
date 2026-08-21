package com.splitwise.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Input for creating an expense. Use {@link Builder} so callers only supply
 * the fields required by the chosen {@link SplitType}.
 */
public final class ExpenseRequest {

    private final String description;
    private final Money amount;
    private final String paidByUserId;
    private final SplitType splitType;
    private final List<String> participantIds;
    private final List<Money> exactAmounts;
    private final List<BigDecimal> percentages;
    private final List<Integer> shares;
    private final String groupId;

    private ExpenseRequest(Builder builder) {
        this.description = builder.description;
        this.amount = builder.amount;
        this.paidByUserId = builder.paidByUserId;
        this.splitType = builder.splitType;
        this.participantIds = List.copyOf(builder.participantIds);
        this.exactAmounts = List.copyOf(builder.exactAmounts);
        this.percentages = List.copyOf(builder.percentages);
        this.shares = List.copyOf(builder.shares);
        this.groupId = builder.groupId;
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

    public List<String> getParticipantIds() {
        return participantIds;
    }

    public List<Money> getExactAmounts() {
        return exactAmounts;
    }

    public List<BigDecimal> getPercentages() {
        return percentages;
    }

    public List<Integer> getShares() {
        return shares;
    }

    public String getGroupId() {
        return groupId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String description;
        private Money amount;
        private String paidByUserId;
        private SplitType splitType = SplitType.EQUAL;
        private final List<String> participantIds = new ArrayList<>();
        private final List<Money> exactAmounts = new ArrayList<>();
        private final List<BigDecimal> percentages = new ArrayList<>();
        private final List<Integer> shares = new ArrayList<>();
        private String groupId;

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder paidBy(String userId) {
            this.paidByUserId = userId;
            return this;
        }

        public Builder splitType(SplitType splitType) {
            this.splitType = splitType;
            return this;
        }

        public Builder participants(List<String> participantIds) {
            this.participantIds.clear();
            this.participantIds.addAll(participantIds);
            return this;
        }

        public Builder exactAmounts(List<Money> amounts) {
            this.exactAmounts.clear();
            this.exactAmounts.addAll(amounts);
            return this;
        }

        public Builder percentages(List<BigDecimal> percentages) {
            this.percentages.clear();
            this.percentages.addAll(percentages);
            return this;
        }

        public Builder shares(List<Integer> shares) {
            this.shares.clear();
            this.shares.addAll(shares);
            return this;
        }

        public Builder groupId(String groupId) {
            this.groupId = groupId;
            return this;
        }

        public ExpenseRequest build() {
            Objects.requireNonNull(description, "description");
            Objects.requireNonNull(amount, "amount");
            Objects.requireNonNull(paidByUserId, "paidByUserId");
            Objects.requireNonNull(splitType, "splitType");
            if (!amount.isPositive()) {
                throw new IllegalArgumentException("Expense amount must be positive");
            }
            if (participantIds.isEmpty()) {
                throw new IllegalArgumentException("At least one participant is required");
            }
            return new ExpenseRequest(this);
        }
    }
}
