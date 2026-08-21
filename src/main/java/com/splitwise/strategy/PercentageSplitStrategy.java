package com.splitwise.strategy;

import com.splitwise.exception.InvalidSplitException;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Money;
import com.splitwise.model.Split;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class PercentageSplitStrategy implements SplitStrategy {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public List<Split> calculateSplits(ExpenseRequest request) {
        List<String> participants = request.getParticipantIds();
        List<BigDecimal> percentages = request.getPercentages();
        if (participants.size() != percentages.size()) {
            throw new InvalidSplitException("Percentage split needs one percent per participant");
        }
        BigDecimal percentSum = BigDecimal.ZERO;
        for (BigDecimal p : percentages) {
            if (p.compareTo(BigDecimal.ZERO) < 0) {
                throw new InvalidSplitException("Percentages cannot be negative");
            }
            percentSum = percentSum.add(p);
        }
        if (percentSum.compareTo(HUNDRED) != 0) {
            throw new InvalidSplitException("Percentages must sum to 100, got " + percentSum);
        }

        long totalCents = request.getAmount().cents();
        List<Split> splits = new ArrayList<>(participants.size());
        long allocated = 0;
        for (int i = 0; i < participants.size(); i++) {
            long share;
            if (i == participants.size() - 1) {
                share = totalCents - allocated;
            } else {
                share = BigDecimal.valueOf(totalCents)
                        .multiply(percentages.get(i))
                        .divideToIntegralValue(HUNDRED)
                        .longValue();
                allocated += share;
            }
            splits.add(new Split(participants.get(i), Money.fromCents(share)));
        }
        return splits;
    }
}
